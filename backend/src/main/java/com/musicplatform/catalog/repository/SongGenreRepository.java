package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.SongGenre;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/** Truy cập bảng song_genre (quan hệ N-N giữa bài và genre) bằng JDBC. Rule 5. */
@Repository
public class SongGenreRepository {

    private static final RowMapper<SongGenre> ROW = (rs, i) ->
            new SongGenre(rs.getInt("song_id"), rs.getInt("genre_id"), rs.getString("genre_name"));

    private final JdbcClient jdbc;

    public SongGenreRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Genre của cả danh sách bài trong 1 query. Danh sách rỗng là lỗi SQL "IN ()": nơi gọi phải kiểm trước. */
    public List<SongGenre> findWithGenre(Collection<Integer> songIds) {
        return jdbc.sql("""
                        SELECT sg.song_id, sg.genre_id, g.genre_name
                        FROM song_genre sg JOIN genre g ON g.genre_id = sg.genre_id
                        WHERE sg.song_id IN (:songIds)
                        ORDER BY sg.song_id, g.genre_name
                        """)
                .param("songIds", songIds)
                .query(ROW)
                .list();
    }

    public boolean existsByGenreId(int genreId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM song_genre WHERE genre_id = :genreId)")
                .param("genreId", genreId)
                .query(Boolean.class)
                .single();
    }

    public void insert(int songId, int genreId) {
        jdbc.sql("INSERT INTO song_genre (song_id, genre_id) VALUES (:songId, :genreId)")
                .param("songId", songId)
                .param("genreId", genreId)
                .update();
    }

    public void deleteBySongId(int songId) {
        jdbc.sql("DELETE FROM song_genre WHERE song_id = :songId")
                .param("songId", songId)
                .update();
    }
}
