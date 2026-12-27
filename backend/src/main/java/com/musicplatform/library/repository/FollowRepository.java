package com.musicplatform.library.repository;

import com.musicplatform.library.entity.Follow;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/** Truy cập bảng follow bằng JDBC (Rule 18: unfollow = xoá dòng). PK (user_id, artist_id). */
@Repository
public class FollowRepository {

    private static final RowMapper<Follow> ROW = (rs, i) -> {
        Follow f = new Follow();
        f.setUserId(rs.getInt("user_id"));
        f.setArtistId(rs.getInt("artist_id"));
        f.setFollowedTime(rs.getObject("followed_time", LocalDateTime.class));
        return f;
    };

    private final JdbcClient jdbc;

    public FollowRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Số follower của nghệ sĩ (dùng idx_follow_artist, vì PK bắt đầu bằng user_id). */
    public long countByArtistId(int artistId) {
        return jdbc.sql("SELECT COUNT(*) FROM follow WHERE artist_id = :artistId")
                .param("artistId", artistId)
                .query(Long.class)
                .single();
    }

    /** Nghệ sĩ tôi đang theo dõi, mới follow trước (dùng PK (user_id, artist_id)). */
    public List<Follow> findByUserIdOrderByFollowedTimeDescArtistIdDesc(int userId) {
        return jdbc.sql("SELECT user_id, artist_id, followed_time FROM follow WHERE user_id = :userId "
                        + "ORDER BY followed_time DESC, artist_id DESC")
                .param("userId", userId)
                .query(ROW)
                .list();
    }

    public boolean exists(int userId, int artistId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM follow WHERE user_id = :userId AND artist_id = :artistId)")
                .param("userId", userId)
                .param("artistId", artistId)
                .query(Boolean.class)
                .single();
    }

    public void insert(int userId, int artistId, LocalDateTime followedTime) {
        jdbc.sql("INSERT INTO follow (user_id, artist_id, followed_time) "
                        + "VALUES (:userId, :artistId, :followedTime)")
                .param("userId", userId)
                .param("artistId", artistId)
                .param("followedTime", followedTime)
                .update();
    }

    /** Unfollow = xoá dòng (Rule 18). Không có dòng thì không làm gì (idempotent). */
    public void delete(int userId, int artistId) {
        jdbc.sql("DELETE FROM follow WHERE user_id = :userId AND artist_id = :artistId")
                .param("userId", userId)
                .param("artistId", artistId)
                .update();
    }
}
