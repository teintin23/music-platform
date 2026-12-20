package com.musicplatform.admin;

import com.musicplatform.security.JwtService;
import com.musicplatform.storage.service.FileStorage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Admin API + catalog thật trên PostgreSQL của docker compose. Mỗi test rollback.
 * US-12-AC3, AC4 · Rule 28.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminModerationIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtService jwt;
    @MockitoBean FileStorage storage;

    private int insertUser(String role) {
        String name = "t_" + UUID.randomUUID().toString().substring(0, 12);
        return jdbc.queryForObject("insert into app_user (username, email, password_hash, role) "
                + "values (?, ?, 'x', ?) returning user_id", Integer.class, name, name + "@test.local", role);
    }

    private int insertSong(String title) {
        int artist = insertUser("listener");
        jdbc.update("insert into artist (artist_id, artist_name) values (?, ?)", artist, "A " + title);
        int genre = jdbc.queryForObject("insert into genre (genre_name) values (?) returning genre_id",
                Integer.class, "g_" + UUID.randomUUID().toString().substring(0, 8));
        int song = jdbc.queryForObject("insert into song (title, duration, file_url) values (?, 20, 'songs/x.mp3') "
                + "returning song_id", Integer.class, title);
        jdbc.update("insert into song_artist values (?, ?, 'main')", song, artist);
        jdbc.update("insert into song_genre values (?, ?)", song, genre);
        return song;
    }

    private String bearer(int userId, String role) {
        return "Bearer " + jwt.issue(userId, "t" + userId, role).token();
    }

    @Test
    void removeThenRestoreSong_recordsAdminAndTime_rule28() throws Exception {
        int admin = insertUser("admin");
        String title = "Mod " + UUID.randomUUID().toString().substring(0, 8);
        int song = insertSong(title);

        mvc.perform(post("/api/admin/catalog/songs/" + song + "/remove").header("Authorization", bearer(admin, "admin")))
                .andExpect(status().isNoContent());
        Map<String, Object> row = jdbc.queryForMap("select removed_by, removed_time from song where song_id = ?", song);
        assertThat(row.get("removed_by")).isEqualTo(admin);
        assertThat(row.get("removed_time")).isNotNull();

        // Danh sách admin vẫn thấy bài đã gỡ kèm người gỡ (US-12-AC3)
        mvc.perform(get("/api/admin/catalog/songs").param("q", title).param("removed", "true")
                        .header("Authorization", bearer(admin, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].song.id").value(song))
                .andExpect(jsonPath("$.items[0].removedBy").value(admin));

        mvc.perform(post("/api/admin/catalog/songs/" + song + "/restore").header("Authorization", bearer(admin, "admin")))
                .andExpect(status().isNoContent());
        row = jdbc.queryForMap("select removed_by, removed_time from song where song_id = ?", song);
        assertThat(row.get("removed_by")).isNull();
        assertThat(row.get("removed_time")).isNull();
    }
}
