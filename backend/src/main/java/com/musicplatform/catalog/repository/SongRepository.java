package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Album;
import com.musicplatform.catalog.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Truy cập bảng song bằng JDBC. Mọi câu SELECT lấy sẵn album trong cùng một JOIN nên không phát sinh N+1.
 * Tham số :ten được điền qua PreparedStatement (chống SQL injection); chỉ ghép chuỗi từ hằng số trong code.
 */
@Repository
public class SongRepository {

    /** LEFT JOIN vì single không có album (Rule 6). */
    private static final String FROM = " FROM song s LEFT JOIN album al ON al.album_id = s.album_id ";

    private static final String SELECT = """
            SELECT s.song_id, s.title, s.duration, s.file_url, s.cover_url, s.uploaded_time, s.removed_by,
                   al.album_id, al.title AS album_title, al.cover_url AS album_cover_url
            """ + FROM;

    /** Rule 28: bài, album chứa bài và main artist đều chưa bị gỡ. Cần alias s (song) và al (album, LEFT JOIN). */
    static final String VISIBLE = """
             s.removed_by IS NULL
             AND al.removed_by IS NULL
             AND EXISTS (SELECT 1
                         FROM song_artist m JOIN artist ma ON ma.artist_id = m.artist_id
                         WHERE m.song_id = s.song_id AND m.credit_role = 'main' AND ma.removed_by IS NULL)
            """;

    private static final String HAS_GENRE = """
             AND EXISTS (SELECT 1 FROM song_genre sg WHERE sg.song_id = s.song_id AND sg.genre_id = :genreId)
            """;

    private static final String ADMIN_FILTER = """
             WHERE s.title ILIKE :contains ESCAPE '!'
               AND ((:withRemoved AND s.removed_by IS NOT NULL) OR (:withActive AND s.removed_by IS NULL))
            """;

    /** song_id là tie-breaker: hai bài trùng giờ vẫn có thứ tự cố định, không lặp hay sót giữa các trang. */
    private static final String NEWEST_FIRST = " ORDER BY s.uploaded_time DESC, s.song_id DESC ";

    private static final RowMapper<Song> ROW = (rs, i) -> {
        Song s = new Song();
        s.setId(rs.getInt("song_id"));
        s.setTitle(rs.getString("title"));
        s.setDuration(rs.getInt("duration"));
        s.setFileKey(rs.getString("file_url"));
        s.setCoverKey(rs.getString("cover_url"));
        s.setUploadedTime(rs.getObject("uploaded_time", LocalDateTime.class));
        s.setRemovedBy(rs.getObject("removed_by", Integer.class));
        Integer albumId = rs.getObject("album_id", Integer.class);
        if (albumId != null) {
            Album album = new Album();
            album.setId(albumId);
            album.setTitle(rs.getString("album_title"));
            album.setCoverKey(rs.getString("album_cover_url"));
            s.setAlbum(album);
        }
        return s;
    };

    private final JdbcClient jdbc;

    public SongRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc: listener, artist ---------------------------------------------

    /** Newest releases (Rule 10). */
    public Page<Song> findNewest(Pageable pageable) {
        return page(" WHERE " + VISIBLE, Map.of(), pageable);
    }

    public Page<Song> findByGenre(int genreId, Pageable pageable) {
        return page(" WHERE " + VISIBLE + HAS_GENRE, Map.of("genreId", genreId), pageable);
    }

    /** Gọi với danh sách rỗng là lỗi SQL "IN ()": nơi gọi phải kiểm trước. */
    public List<Song> findVisible(Collection<Integer> ids) {
        return jdbc.sql(SELECT + " WHERE " + VISIBLE + " AND s.song_id IN (:ids)")
                .param("ids", ids)
                .query(ROW)
                .list();
    }

    public Optional<Integer> findVisibleDuration(int id) {
        return jdbc.sql("SELECT s.duration " + FROM + " WHERE " + VISIBLE + " AND s.song_id = :id")
                .param("id", id)
                .query(Integer.class)
                .optional();
    }

    /** Track list: theo thứ tự upload. */
    public List<Song> findByAlbum(int albumId) {
        return jdbc.sql(SELECT + " WHERE " + VISIBLE
                        + " AND s.album_id = :albumId ORDER BY s.uploaded_time, s.song_id")
                .param("albumId", albumId)
                .query(ROW)
                .list();
    }

    /** Single của artist (main, không thuộc album) và bài artist là featured, trong một query. */
    public List<Song> findSinglesAndAppearances(int artistId) {
        return jdbc.sql(SELECT + " WHERE " + VISIBLE + """
                         AND EXISTS (SELECT 1 FROM song_artist c
                                     WHERE c.song_id = s.song_id AND c.artist_id = :artistId
                                       AND (c.credit_role = 'featured' OR s.album_id IS NULL))
                        """ + NEWEST_FIRST)
                .param("artistId", artistId)
                .query(ROW)
                .list();
    }

    /** Mọi bài artist được credit, main hoặc featured. */
    public List<Song> findCredited(int artistId) {
        return jdbc.sql(SELECT + " WHERE " + VISIBLE + """
                         AND EXISTS (SELECT 1 FROM song_artist c
                                     WHERE c.song_id = s.song_id AND c.artist_id = :artistId)
                        """ + NEWEST_FIRST)
                .param("artistId", artistId)
                .query(ROW)
                .list();
    }

    /** Tên bắt đầu bằng từ khoá xếp trước. contains, startsWith: mẫu của LikePattern, '!' là ký tự escape. */
    public List<Song> search(String contains, String startsWith, int limit) {
        return jdbc.sql(SELECT + " WHERE " + VISIBLE + """
                         AND s.title ILIKE :contains ESCAPE '!'
                        ORDER BY CASE WHEN s.title ILIKE :startsWith ESCAPE '!' THEN 0 ELSE 1 END,
                                 s.title, s.song_id
                        LIMIT :limit
                        """)
                .param("contains", contains)
                .param("startsWith", startsWith)
                .param("limit", limit)
                .query(ROW)
                .list();
    }

    // ---- đọc: admin (thấy cả bài đã gỡ) ------------------------------------

    public boolean existsById(int id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM song WHERE song_id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public Page<Song> findForAdmin(String contains, boolean withRemoved, boolean withActive, Pageable pageable) {
        return page(ADMIN_FILTER,
                Map.of("contains", contains, "withRemoved", withRemoved, "withActive", withActive), pageable);
    }

    // ---- ghi ---------------------------------------------------------------

    /** uploaded_time lấy DEFAULT now() của bảng (Rule 10). albumId null = single (Rule 6). */
    public int insert(String title, int duration, String fileKey, String coverKey, Integer albumId) {
        return jdbc.sql("""
                        INSERT INTO song (title, duration, file_url, cover_url, album_id)
                        VALUES (:title, :duration, :fileKey, :coverKey, :albumId)
                        RETURNING song_id
                        """)
                .param("title", title)
                .param("duration", duration)
                .param("fileKey", fileKey)
                .param("coverKey", coverKey)
                .param("albumId", albumId)
                .query(Integer.class)
                .single();
    }

    public void updateTitle(int id, String title) {
        jdbc.sql("UPDATE song SET title = :title WHERE song_id = :id")
                .param("title", title)
                .param("id", id)
                .update();
    }

    /** albumId null = đưa bài ra khỏi album, thành single (Rule 6). */
    public void updateAlbum(int id, Integer albumId) {
        jdbc.sql("UPDATE song SET album_id = :albumId WHERE song_id = :id")
                .param("albumId", albumId)
                .param("id", id)
                .update();
    }

    /** Rule 28: soft delete. Gỡ lần hai không đổi admin đã gỡ đầu tiên. */
    public void remove(int id, int adminId) {
        jdbc.sql("UPDATE song SET removed_by = :adminId WHERE song_id = :id AND removed_by IS NULL")
                .param("adminId", adminId)
                .param("id", id)
                .update();
    }

    public void restore(int id) {
        jdbc.sql("UPDATE song SET removed_by = NULL WHERE song_id = :id")
                .param("id", id)
                .update();
    }

    // ---- phân trang --------------------------------------------------------

    /** Trang bài mới nhất trước; COUNT(*) dùng cùng điều kiện và chỉ chạy khi chưa suy ra được tổng số. */
    private Page<Song> page(String where, Map<String, Object> params, Pageable pageable) {
        List<Song> content = jdbc.sql(SELECT + where + NEWEST_FIRST + " LIMIT :limit OFFSET :offset")
                .params(params)
                .param("limit", pageable.getPageSize())
                .param("offset", pageable.getOffset())
                .query(ROW)
                .list();
        return PageableExecutionUtils.getPage(content, pageable,
                () -> jdbc.sql("SELECT COUNT(*) " + FROM + where).params(params).query(Long.class).single());
    }
}
