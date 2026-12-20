package com.musicplatform.library;

import com.musicplatform.security.JwtService;
import com.musicplatform.storage.service.FileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/** Chạy trên PostgreSQL của docker compose với catalog thật; dữ liệu tạo trong test, mỗi test rollback. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class LibraryTestBase {

    @Autowired protected MockMvc mvc;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired private JwtService jwt;
    @MockitoBean protected FileStorage storage;

    @BeforeEach
    void stubStorage() {
        when(storage.presignedGetUrl(anyString())).thenAnswer(i -> "http://storage/" + i.getArgument(0));
    }

    protected int user() {
        String name = "t_" + UUID.randomUUID().toString().substring(0, 12);
        return jdbc.queryForObject("insert into app_user (username, email, password_hash, role) "
                + "values (?, ?, 'x', 'listener') returning user_id", Integer.class, name, name + "@test.local");
    }

    protected int artist() {
        int id = user();
        jdbc.update("insert into artist (artist_id, artist_name) values (?, ?)", id, "Artist " + id);
        return id;
    }

    protected int song() {
        int artist = artist();
        int genre = jdbc.queryForObject("insert into genre (genre_name) values (?) returning genre_id",
                Integer.class, "g_" + UUID.randomUUID().toString().substring(0, 8));
        int id = jdbc.queryForObject("insert into song (title, duration, file_url, cover_url) "
                + "values (?, 20, 'songs/x.mp3', ?) returning song_id", Integer.class,
                "Song " + UUID.randomUUID().toString().substring(0, 6), "covers/" + UUID.randomUUID());
        jdbc.update("insert into song_artist values (?, ?, 'main')", id, artist);
        jdbc.update("insert into song_genre values (?, ?)", id, genre);
        return id;
    }

    /** Rule 28: admin gỡ. */
    protected void removeSong(int songId) {
        jdbc.update("update song set removed_by = 1, removed_time = now() where song_id = ?", songId);
    }

    protected void removeArtist(int artistId) {
        jdbc.update("update artist set removed_by = 1, removed_time = now() where artist_id = ?", artistId);
    }

    protected int playlist(int owner, boolean isPublic) {
        return jdbc.queryForObject("insert into playlist (user_id, name, is_public) values (?, 'P', ?) "
                + "returning playlist_id", Integer.class, owner, isPublic);
    }

    protected void addRow(int playlistId, int songId, int position) {
        jdbc.update("insert into playlist_song (playlist_id, song_id, position) values (?, ?, ?)",
                playlistId, songId, position);
    }

    /** song_id theo position tăng dần. */
    protected List<Integer> order(int playlistId) {
        return jdbc.queryForList("select song_id from playlist_song where playlist_id = ? order by position",
                Integer.class, playlistId);
    }

    protected List<Integer> positions(int playlistId) {
        return jdbc.queryForList("select position from playlist_song where playlist_id = ? order by position",
                Integer.class, playlistId);
    }

    protected MockHttpServletRequestBuilder as(int userId, MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + jwt.issue(userId, "t" + userId, "listener").token());
    }

    protected static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String body) {
        return req.contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
