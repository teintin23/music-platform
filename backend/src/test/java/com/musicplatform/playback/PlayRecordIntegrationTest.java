package com.musicplatform.playback;

import com.musicplatform.playback.entity.Play;
import com.musicplatform.playback.repository.PlayRepository;
import com.musicplatform.security.JwtService;
import com.musicplatform.storage.service.FileStorage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * POST /api/plays trên PostgreSQL thật: bảng play có khoá (user_id, song_id, started_time) (ADR 0006).
 * Rule 13, 14. Mỗi test rollback.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlayRecordIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtService jwt;
    @Autowired PlayRepository playRepository;
    @MockitoBean FileStorage storage;

    private int insertUser() {
        String name = "t_" + UUID.randomUUID().toString().substring(0, 12);
        return jdbc.queryForObject("insert into app_user (username, email, password_hash, role) "
                + "values (?, ?, 'x', 'listener') returning user_id", Integer.class, name, name + "@test.local");
    }

    private int insertSong() {
        int artist = insertUser();
        jdbc.update("insert into artist (artist_id, artist_name) values (?, 'Play test artist')", artist);
        int genre = jdbc.queryForObject("insert into genre (genre_name) values (?) returning genre_id",
                Integer.class, "g_" + UUID.randomUUID().toString().substring(0, 8));
        int song = jdbc.queryForObject("insert into song (title, duration, file_url) values ('Play test', 30, "
                + "'songs/x.mp3') returning song_id", Integer.class);
        jdbc.update("insert into song_artist values (?, ?, 'main')", song, artist);
        jdbc.update("insert into song_genre values (?, ?)", song, genre);
        return song;
    }

    private void record(int user, int song, String startedTime, int seconds) throws Exception {
        mvc.perform(post("/api/plays")
                        .header("Authorization", "Bearer " + jwt.issue(user, "t" + user, "listener").token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"songId\":" + song + ",\"startedTime\":\"" + startedTime
                                + "\",\"secondListened\":" + seconds + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isStream").value(seconds >= 15))
                .andExpect(jsonPath("$.playId").doesNotExist());
    }

    private List<Map<String, Object>> plays(int user, int song) {
        return jdbc.queryForList("select started_time, second_listened from play where user_id = ? and song_id = ? "
                + "order by started_time", user, song);
    }

    private static LocalDateTime startedTime(Map<String, Object> row) {
        return ((Timestamp) row.get("started_time")).toLocalDateTime();
    }

    @Test
    @DisplayName("Rule 14: nghe lại cùng bài ở thời điểm khác là một dòng mới")
    void replay_atAnotherTime_isANewRow_rule14() throws Exception {
        int user = insertUser();
        int song = insertSong();

        record(user, song, "2026-12-14T10:00:00", 20);
        record(user, song, "2026-12-14T10:05:00", 10);

        List<Map<String, Object>> rows = plays(user, song);
        assertThat(rows).hasSize(2);
        assertThat(rows.get(1).get("second_listened")).isEqualTo(10);
    }

    @Test
    @DisplayName("started_time lưu đúng giờ client gửi (giờ Việt Nam), không lệch theo múi giờ")
    void startedTime_isStoredAsSent() throws Exception {
        int user = insertUser();
        int song = insertSong();

        record(user, song, "2026-12-14T10:00:00", 20);

        assertThat(startedTime(plays(user, song).getFirst())).isEqualTo(LocalDateTime.of(2026, 12, 14, 10, 0));
    }

    @Test
    @DisplayName("Ghi LocalDateTime qua entity JPA (library, chart, user dùng đường này) cũng giữ nguyên giờ")
    void entityWrite_keepsWallClockTime() {
        int user = insertUser();
        int song = insertSong();
        Play play = new Play();
        play.setUserId(user);
        play.setSongId(song);
        play.setStartedTime(LocalDateTime.of(2026, 12, 14, 23, 30));
        play.setSecondListened(20);
        playRepository.saveAndFlush(play);

        assertThat(startedTime(plays(user, song).getFirst())).isEqualTo(LocalDateTime.of(2026, 12, 14, 23, 30));
    }

    @Test
    @DisplayName("Gửi lại đúng một lượt nghe (cùng user, bài, started_time) vẫn 201 nhưng không ghi thêm dòng")
    void samePlay_sentTwice_isStoredOnce() throws Exception {
        int user = insertUser();
        int song = insertSong();

        record(user, song, "2026-12-14T10:00:00", 20);
        record(user, song, "2026-12-14T10:00:00", 20);

        assertThat(plays(user, song)).hasSize(1);
    }
}
