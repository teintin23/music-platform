package com.musicplatform.catalog;

import com.musicplatform.security.JwtService;
import com.musicplatform.storage.service.FileStorage;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Chạy trên PostgreSQL của docker compose, mỗi test tự rollback. Dữ liệu tạo trong test, không phụ thuộc seed.
 * Storage là mock: URL của key k là "http://storage/k".
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class CatalogTestBase {

    @Autowired protected MockMvc mvc;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected EntityManager em;
    @Autowired private JwtService jwt;
    @MockitoBean protected FileStorage storage;

    @BeforeEach
    void stubStorage() {
        when(storage.presignedGetUrl(anyString())).thenAnswer(i -> "http://storage/" + i.getArgument(0));
        when(storage.put(anyString(), any(), anyLong(), anyString()))
                .thenAnswer(i -> i.getArgument(0) + "/" + UUID.randomUUID());
    }

    protected int user(String role) {
        String name = "t_" + UUID.randomUUID().toString().substring(0, 12);
        return jdbc.queryForObject("insert into app_user (username, email, password_hash, role) "
                + "values (?, ?, 'x', ?) returning user_id", Integer.class, name, name + "@test.local", role);
    }

    protected int listener() {
        return user("listener");
    }

    protected int admin() {
        return user("admin");
    }

    protected int artist(String name) {
        int id = listener();
        jdbc.update("insert into artist (artist_id, artist_name) values (?, ?)", id, name);
        return id;
    }

    protected int genre(String name) {
        return jdbc.queryForObject("insert into genre (genre_name) values (?) returning genre_id", Integer.class, name);
    }

    protected int album(int artistId, String title) {
        return jdbc.queryForObject("insert into album (artist_id, title, cover_url) values (?, ?, 'covers/album') "
                + "returning album_id", Integer.class, artistId, title);
    }

    /** Bài mới hơn mọi bài trong seed; bài tạo sau thì mới hơn (id lớn hơn). */
    protected int song(String title, int mainArtist, int genreId, Integer albumId, int... featured) {
        int id = jdbc.queryForObject("insert into song (title, duration, file_url, album_id, uploaded_time) "
                        + "values (?, 30, 'songs/x.mp3', ?, now() + interval '1 day') returning song_id",
                Integer.class, title, albumId);
        jdbc.update("insert into song_artist values (?, ?, 'main')", id, mainArtist);
        for (int f : featured) {
            jdbc.update("insert into song_artist values (?, ?, 'featured')", id, f);
        }
        jdbc.update("insert into song_genre values (?, ?)", id, genreId);
        return id;
    }

    protected void remove(String table, int id) {
        jdbc.update("update " + table + " set removed_by = ?, removed_time = now() where " + table + "_id = ?",
                admin(), id);
        em.clear();
    }

    protected int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    protected RequestPostProcessor as(int userId) {
        return as(userId, "listener");
    }

    protected RequestPostProcessor as(int userId, String role) {
        String token = jwt.issue(userId, "t" + userId, role).token();
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    /** Nội dung giả mở đầu bằng thẻ ID3 như file MP3 thật. */
    protected static byte[] mp3(int size) {
        byte[] content = new byte[size];
        content[0] = 'I';
        content[1] = 'D';
        content[2] = '3';
        return content;
    }
}
