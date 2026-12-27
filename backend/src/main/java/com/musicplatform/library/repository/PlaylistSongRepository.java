package com.musicplatform.library.repository;

import com.musicplatform.library.entity.PlaylistSong;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Truy cập bảng playlist_song bằng JDBC (Rule 16).
 * uq_playlist_position là DEFERRABLE INITIALLY DEFERRED: các câu UPDATE position có thể tạm làm
 * 2 dòng trùng vị trí, PostgreSQL chỉ kiểm lúc COMMIT.
 */
@Repository
public class PlaylistSongRepository {

    private static final String COLUMNS = "playlist_id, song_id, added_time, position";

    private static final RowMapper<PlaylistSong> ROW = (rs, i) -> {
        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(rs.getInt("playlist_id"));
        ps.setSongId(rs.getInt("song_id"));
        ps.setAddedTime(rs.getObject("added_time", LocalDateTime.class));
        ps.setPosition(rs.getInt("position"));
        return ps;
    };

    private final JdbcClient jdbc;

    public PlaylistSongRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc ---------------------------------------------------------------

    /** Các bài của một playlist theo thứ tự. */
    public List<PlaylistSong> findByPlaylistIdOrderByPositionAsc(int playlistId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist_song WHERE playlist_id = :playlistId "
                        + "ORDER BY position")
                .param("playlistId", playlistId)
                .query(ROW)
                .list();
    }

    /** Bài của nhiều playlist một lần (đếm số bài, lấy ảnh bìa). Danh sách rỗng thì không gọi. */
    public List<PlaylistSong> findByPlaylistIdInOrderByPlaylistIdAscPositionAsc(Collection<Integer> playlistIds) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist_song WHERE playlist_id IN (:playlistIds) "
                        + "ORDER BY playlist_id, position")
                .param("playlistIds", playlistIds)
                .query(ROW)
                .list();
    }

    /** Một dòng theo khoá chính (playlist_id, song_id). */
    public Optional<PlaylistSong> findById(int playlistId, int songId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM playlist_song "
                        + "WHERE playlist_id = :playlistId AND song_id = :songId")
                .param("playlistId", playlistId)
                .param("songId", songId)
                .query(ROW)
                .optional();
    }

    /** Rule 16: bài đã có trong playlist chưa. */
    public boolean existsByPlaylistIdAndSongId(int playlistId, int songId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM playlist_song "
                        + "WHERE playlist_id = :playlistId AND song_id = :songId)")
                .param("playlistId", playlistId)
                .param("songId", songId)
                .query(Boolean.class)
                .single();
    }

    /** Vị trí lớn nhất; playlist rỗng thì MAX trả NULL nên COALESCE về 0. */
    public int maxPosition(int playlistId) {
        return jdbc.sql("SELECT COALESCE(MAX(position), 0) FROM playlist_song WHERE playlist_id = :playlistId")
                .param("playlistId", playlistId)
                .query(Integer.class)
                .single();
    }

    // ---- ghi ---------------------------------------------------------------

    public void insert(int playlistId, int songId, LocalDateTime addedTime, int position) {
        jdbc.sql("INSERT INTO playlist_song (playlist_id, song_id, added_time, position) "
                        + "VALUES (:playlistId, :songId, :addedTime, :position)")
                .param("playlistId", playlistId)
                .param("songId", songId)
                .param("addedTime", addedTime)
                .param("position", position)
                .update();
    }

    public void delete(int playlistId, int songId) {
        jdbc.sql("DELETE FROM playlist_song WHERE playlist_id = :playlistId AND song_id = :songId")
                .param("playlistId", playlistId)
                .param("songId", songId)
                .update();
    }

    /** Dồn các bài sau vị trí bị xoá lên 1 (US-07-AC5). */
    public void shiftUpAfter(int playlistId, int position) {
        jdbc.sql("UPDATE playlist_song SET position = position - 1 "
                        + "WHERE playlist_id = :playlistId AND position > :position")
                .param("playlistId", playlistId)
                .param("position", position)
                .update();
    }

    /** Đổi thứ tự (US-07-AC6): ghi vị trí mới của một bài. */
    public void updatePosition(int playlistId, int songId, int position) {
        jdbc.sql("UPDATE playlist_song SET position = :position "
                        + "WHERE playlist_id = :playlistId AND song_id = :songId")
                .param("position", position)
                .param("playlistId", playlistId)
                .param("songId", songId)
                .update();
    }
}
