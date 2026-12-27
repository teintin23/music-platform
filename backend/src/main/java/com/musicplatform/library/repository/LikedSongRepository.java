package com.musicplatform.library.repository;

import com.musicplatform.library.entity.LikedSong;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Truy cập bảng liked_song bằng JDBC (Rule 17). PK (user_id, song_id): thích 1 bài 1 lần. */
@Repository
public class LikedSongRepository {

    private static final RowMapper<LikedSong> ROW = (rs, i) -> {
        LikedSong l = new LikedSong();
        l.setUserId(rs.getInt("user_id"));
        l.setSongId(rs.getInt("song_id"));
        l.setLikedTime(rs.getObject("liked_time", LocalDateTime.class));
        return l;
    };

    private final JdbcClient jdbc;

    public LikedSongRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Bài đã thích, mới thích trước (dùng PK (user_id, song_id)). */
    public List<LikedSong> findByUserIdOrderByLikedTimeDescSongIdDesc(int userId) {
        return jdbc.sql("SELECT user_id, song_id, liked_time FROM liked_song WHERE user_id = :userId "
                        + "ORDER BY liked_time DESC, song_id DESC")
                .param("userId", userId)
                .query(ROW)
                .list();
    }

    /** Trong các bài đang hiện trên màn hình, bài nào tôi đã thích (tô trái tim). */
    public List<Integer> findLikedSongIds(int userId, Collection<Integer> songIds) {
        return jdbc.sql("SELECT song_id FROM liked_song WHERE user_id = :userId AND song_id IN (:songIds)")
                .param("userId", userId)
                .param("songIds", songIds)
                .query(Integer.class)
                .list();
    }

    public boolean exists(int userId, int songId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM liked_song WHERE user_id = :userId AND song_id = :songId)")
                .param("userId", userId)
                .param("songId", songId)
                .query(Boolean.class)
                .single();
    }

    public void insert(int userId, int songId, LocalDateTime likedTime) {
        jdbc.sql("INSERT INTO liked_song (user_id, song_id, liked_time) VALUES (:userId, :songId, :likedTime)")
                .param("userId", userId)
                .param("songId", songId)
                .param("likedTime", likedTime)
                .update();
    }

    /** Bỏ thích. Không có dòng thì không làm gì (idempotent). */
    public void delete(int userId, int songId) {
        jdbc.sql("DELETE FROM liked_song WHERE user_id = :userId AND song_id = :songId")
                .param("userId", userId)
                .param("songId", songId)
                .update();
    }
}
