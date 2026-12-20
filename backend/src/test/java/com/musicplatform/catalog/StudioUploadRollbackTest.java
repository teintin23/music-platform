package com.musicplatform.catalog;

import com.musicplatform.catalog.dto.SongUploadData;
import com.musicplatform.catalog.service.StudioService;
import com.musicplatform.storage.service.FileStorage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Cần COMMIT / ROLLBACK thật nên không @Transactional; dữ liệu được dọn sau mỗi test. */
@SpringBootTest
class StudioUploadRollbackTest {

    @Autowired StudioService studio;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate tx;
    @MockitoBean FileStorage storage;

    private int artistId;
    private int genreId;
    private final String title = "Rollback " + UUID.randomUUID();

    @BeforeEach
    void data() {
        String name = "t_" + UUID.randomUUID().toString().substring(0, 12);
        artistId = jdbc.queryForObject("insert into app_user (username, email, password_hash) values (?, ?, 'x') "
                + "returning user_id", Integer.class, name, name + "@test.local");
        jdbc.update("insert into artist (artist_id, artist_name) values (?, ?)", artistId, name);
        genreId = jdbc.queryForObject("insert into genre (genre_name) values (?) returning genre_id",
                Integer.class, name);
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from song where title = ?", title);
        jdbc.update("delete from genre where genre_id = ?", genreId);
        jdbc.update("delete from app_user where user_id = ?", artistId);
    }

    @Test
    @DisplayName("US-04-AC7 DB lỗi sau khi file đã lên storage: xoá cả mp3 lẫn ảnh bìa, không có dòng song nào")
    void upload_databaseFails_deletesStoredObjects() {
        when(storage.put(eq("songs"), any(), anyLong(), anyString())).thenReturn("songs/a.mp3");
        // Key dài hơn VARCHAR(255) → INSERT song thất bại
        String tooLong = "covers/" + "x".repeat(300);
        when(storage.put(eq("covers"), any(), anyLong(), anyString())).thenReturn(tooLong);

        assertThatThrownBy(() -> studio.upload(artistId,
                new SongUploadData(title, 30, List.of(genreId), null, null),
                new MockMultipartFile("file", "a.mp3", "audio/mpeg", CatalogTestBase.mp3(10)),
                new MockMultipartFile("cover", "a.png", "image/png", new byte[10])))
                .isInstanceOf(DataAccessException.class);

        verify(storage).delete("songs/a.mp3");
        verify(storage).delete(tooLong);
        assertThat(songCount()).isZero();
    }

    @Test
    @DisplayName("Rule 5, 8: DB từ chối COMMIT bài thiếu genre hoặc thiếu main artist")
    void database_rejectsIncompleteSong_rule5_rule8() {
        assertThatThrownBy(() -> tx.executeWithoutResult(s -> {
            int id = insertSong();
            jdbc.update("insert into song_artist values (?, ?, 'main')", id, artistId);
        })).hasStackTraceContaining("at least one genre");

        assertThatThrownBy(() -> tx.executeWithoutResult(s -> {
            int id = insertSong();
            jdbc.update("insert into song_genre values (?, ?)", id, genreId);
        })).hasStackTraceContaining("exactly one main artist");
        assertThat(songCount()).isZero();
    }

    private int insertSong() {
        return jdbc.queryForObject("insert into song (title, duration, file_url) values (?, 30, 'x') returning song_id",
                Integer.class, title);
    }

    private int songCount() {
        return jdbc.queryForObject("select count(*) from song where title = ?", Integer.class, title);
    }
}
