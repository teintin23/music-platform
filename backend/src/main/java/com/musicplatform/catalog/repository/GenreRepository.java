package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Genre;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/** Truy cập bảng genre bằng JDBC. Rule 11: tên duy nhất, so không phân biệt hoa thường. */
@Repository
public class GenreRepository {

    private static final RowMapper<Genre> ROW =
            (rs, i) -> new Genre(rs.getInt("genre_id"), rs.getString("genre_name"));

    private static final RowMapper<GenreCount> COUNT_ROW =
            (rs, i) -> new GenreCount(rs.getInt("genre_id"), rs.getString("genre_name"), rs.getLong("song_count"));

    private final JdbcClient jdbc;

    public GenreRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc ---------------------------------------------------------------

    public boolean existsById(int id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM genre WHERE genre_id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public boolean existsByNameIgnoreCase(String name) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM genre WHERE upper(genre_name) = upper(:name))")
                .param("name", name)
                .query(Boolean.class)
                .single();
    }

    /** Lúc đổi tên: chỉ tính trùng với genre KHÁC. */
    public boolean existsByNameIgnoreCaseAndIdNot(String name, int id) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM genre
                                       WHERE upper(genre_name) = upper(:name) AND genre_id <> :id)
                        """)
                .param("name", name)
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    /** Gọi với danh sách rỗng là lỗi SQL "IN ()": nơi gọi phải kiểm trước. */
    public int countByIds(Collection<Integer> ids) {
        return jdbc.sql("SELECT COUNT(*) FROM genre WHERE genre_id IN (:ids)")
                .param("ids", ids)
                .query(Integer.class)
                .single();
    }

    /** Chỉ đếm bài listener nhìn thấy (Rule 28). */
    public List<GenreCount> findAllWithVisibleSongCount() {
        return jdbc.sql("""
                        SELECT g.genre_id, g.genre_name,
                               (SELECT COUNT(*)
                                FROM song_genre sg
                                JOIN song s ON s.song_id = sg.song_id
                                LEFT JOIN album al ON al.album_id = s.album_id
                                WHERE sg.genre_id = g.genre_id AND
                        """ + SongRepository.VISIBLE + """
                               ) AS song_count
                        FROM genre g
                        ORDER BY g.genre_name
                        """)
                .query(COUNT_ROW)
                .list();
    }

    /** Đếm mọi bài, kể cả đã gỡ: genre còn bài đã gỡ vẫn không xoá được (Rule 11). */
    public List<GenreCount> findAllWithSongCount() {
        return jdbc.sql("""
                        SELECT g.genre_id, g.genre_name,
                               (SELECT COUNT(*) FROM song_genre sg WHERE sg.genre_id = g.genre_id) AS song_count
                        FROM genre g
                        ORDER BY g.genre_name
                        """)
                .query(COUNT_ROW)
                .list();
    }

    // ---- ghi ---------------------------------------------------------------

    public Genre insert(String name) {
        return jdbc.sql("INSERT INTO genre (genre_name) VALUES (:name) RETURNING genre_id, genre_name")
                .param("name", name)
                .query(ROW)
                .single();
    }

    public void updateName(int id, String name) {
        jdbc.sql("UPDATE genre SET genre_name = :name WHERE genre_id = :id")
                .param("name", name)
                .param("id", id)
                .update();
    }

    /** Genre đang có bài dùng thì DB từ chối nhờ ON DELETE RESTRICT (Rule 11). */
    public void deleteById(int id) {
        jdbc.sql("DELETE FROM genre WHERE genre_id = :id")
                .param("id", id)
                .update();
    }
}
