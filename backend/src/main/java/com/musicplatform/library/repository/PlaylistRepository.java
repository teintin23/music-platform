package com.musicplatform.library.repository;

import com.musicplatform.library.entity.Playlist;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Truy cập bảng playlist bằng JDBC (Rule 15). Kiểm tra chủ playlist làm ở PlaylistService. */
@Repository
public class PlaylistRepository {

    private static final String COLUMNS = "playlist_id, user_id, name, is_public, created_time";

    private static final RowMapper<Playlist> ROW = (rs, i) -> {
        Playlist p = new Playlist();
        p.setPlaylistId(rs.getInt("playlist_id"));
        p.setUserId(rs.getInt("user_id"));
        p.setName(rs.getString("name"));
        p.setPublicPlaylist(rs.getBoolean("is_public"));
        p.setCreatedTime(rs.getObject("created_time", LocalDateTime.class));
        return p;
    };

    private final JdbcClient jdbc;

    public PlaylistRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc ---------------------------------------------------------------

    public Optional<Playlist> findById(int playlistId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist WHERE playlist_id = :playlistId")
                .param("playlistId", playlistId)
                .query(ROW)
                .optional();
    }

    /**
     * Khoá dòng playlist tới hết transaction (SELECT … FOR UPDATE) khi sửa danh sách bài,
     * để 2 request thêm bài cùng lúc không cùng tính ra một position.
     */
    public Optional<Playlist> findForUpdate(int playlistId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist WHERE playlist_id = :playlistId FOR UPDATE")
                .param("playlistId", playlistId)
                .query(ROW)
                .optional();
    }

    /** Playlist của tôi, mới tạo trước; playlist_id là tie-breaker (dùng idx_playlist_user). */
    public List<Playlist> findByUserId(int userId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist WHERE user_id = :userId "
                        + "ORDER BY created_time DESC, playlist_id DESC")
                .param("userId", userId)
                .query(ROW)
                .list();
    }

    /** Playlist public của một người khác (US-07-AC8). */
    public List<Playlist> findPublicByUserId(int userId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist WHERE user_id = :userId AND is_public = TRUE "
                        + "ORDER BY created_time DESC, playlist_id DESC")
                .param("userId", userId)
                .query(ROW)
                .list();
    }

    // ---- ghi ---------------------------------------------------------------

    /** Tạo playlist; RETURNING trả về id và thời điểm tạo. */
    public Playlist insert(int userId, String name, boolean isPublic, LocalDateTime createdTime) {
        return jdbc.sql("INSERT INTO playlist (user_id, name, is_public, created_time) "
                        + "VALUES (:userId, :name, :isPublic, :createdTime) RETURNING " + COLUMNS)
                .param("userId", userId)
                .param("name", name)
                .param("isPublic", isPublic)
                .param("createdTime", createdTime)
                .query(ROW)
                .single();
    }

    public void update(int playlistId, String name, boolean isPublic) {
        jdbc.sql("UPDATE playlist SET name = :name, is_public = :isPublic WHERE playlist_id = :playlistId")
                .param("name", name)
                .param("isPublic", isPublic)
                .param("playlistId", playlistId)
                .update();
    }

    /** playlist_song của playlist này xoá theo nhờ ON DELETE CASCADE. */
    public void deleteById(int playlistId) {
        jdbc.sql("DELETE FROM playlist WHERE playlist_id = :playlistId")
                .param("playlistId", playlistId)
                .update();
    }
}
