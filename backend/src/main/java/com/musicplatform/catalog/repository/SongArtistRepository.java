package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.SongArtist;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/** Truy cập bảng song_artist (quan hệ N-N giữa bài và artist) bằng JDBC. Rules 8, 9. */
@Repository
public class SongArtistRepository {

    private static final RowMapper<SongArtist> ROW = (rs, i) -> new SongArtist(rs.getInt("song_id"),
            rs.getInt("artist_id"), rs.getString("artist_name"), rs.getString("credit_role"));

    private final JdbcClient jdbc;

    public SongArtistRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Credit của cả danh sách bài trong 1 query. Main đứng đầu (Rule 9). Bỏ featured artist đã bị gỡ (Rule 28);
     * main luôn giữ vì admin cần thấy. Danh sách rỗng là lỗi SQL "IN ()": nơi gọi phải kiểm trước.
     */
    public List<SongArtist> findCredits(Collection<Integer> songIds) {
        return jdbc.sql("""
                        SELECT c.song_id, c.artist_id, a.artist_name, c.credit_role
                        FROM song_artist c JOIN artist a ON a.artist_id = c.artist_id
                        WHERE c.song_id IN (:songIds) AND (c.credit_role = 'main' OR a.removed_by IS NULL)
                        ORDER BY c.song_id, CASE WHEN c.credit_role = 'main' THEN 0 ELSE 1 END,
                                 a.artist_name, a.artist_id
                        """)
                .param("songIds", songIds)
                .query(ROW)
                .list();
    }

    public boolean isMainArtist(int songId, int artistId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM song_artist
                                       WHERE song_id = :songId AND artist_id = :artistId AND credit_role = 'main')
                        """)
                .param("songId", songId)
                .param("artistId", artistId)
                .query(Boolean.class)
                .single();
    }

    public void insert(int songId, int artistId, String creditRole) {
        jdbc.sql("INSERT INTO song_artist (song_id, artist_id, credit_role) VALUES (:songId, :artistId, :creditRole)")
                .param("songId", songId)
                .param("artistId", artistId)
                .param("creditRole", creditRole)
                .update();
    }

    /** Giữ lại main: mỗi bài luôn có đúng 1 main artist (Rule 9). */
    public void deleteFeatured(int songId) {
        jdbc.sql("DELETE FROM song_artist WHERE song_id = :songId AND credit_role = 'featured'")
                .param("songId", songId)
                .update();
    }
}
