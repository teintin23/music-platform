package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Album;
import com.musicplatform.catalog.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Truy cập bảng album bằng JDBC. Mỗi câu SELECT lấy sẵn artist sở hữu và số bài. */
@Repository
public class AlbumRepository {

    /** Đếm bằng subquery nên album chưa có bài vẫn hiện, với số 0. */
    private static final String SELECT = """
            SELECT a.album_id, a.title, a.cover_url, a.removed_by,
                   ar.artist_id, ar.artist_name, ar.avatar_url, ar.removed_by AS artist_removed_by,
                   (SELECT COUNT(*) FROM song s
                    WHERE s.album_id = a.album_id AND s.removed_by IS NULL) AS song_count
            FROM album a JOIN artist ar ON ar.artist_id = a.artist_id
            """;

    /** Rule 28: album và artist sở hữu đều chưa bị gỡ. */
    private static final String VISIBLE = " WHERE a.removed_by IS NULL AND ar.removed_by IS NULL ";

    private static final String ADMIN_FILTER = """
             WHERE a.title ILIKE :contains ESCAPE '!'
               AND ((:withRemoved AND a.removed_by IS NOT NULL) OR (:withActive AND a.removed_by IS NULL))
            """;

    private static final RowMapper<AlbumWithCount> ROW = (rs, i) -> {
        Artist artist = new Artist();
        artist.setId(rs.getInt("artist_id"));
        artist.setName(rs.getString("artist_name"));
        artist.setAvatarKey(rs.getString("avatar_url"));
        artist.setRemovedBy(rs.getObject("artist_removed_by", Integer.class));
        Album album = new Album();
        album.setId(rs.getInt("album_id"));
        album.setArtist(artist);
        album.setTitle(rs.getString("title"));
        album.setCoverKey(rs.getString("cover_url"));
        album.setRemovedBy(rs.getObject("removed_by", Integer.class));
        return new AlbumWithCount(album, rs.getInt("song_count"));
    };

    private final JdbcClient jdbc;

    public AlbumRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc: listener, artist ---------------------------------------------

    public Optional<AlbumWithCount> findVisible(int id) {
        return jdbc.sql(SELECT + VISIBLE + " AND a.album_id = :id")
                .param("id", id)
                .query(ROW)
                .optional();
    }

    /** Album không có cột thời gian tạo: id lớn hơn = mới hơn. */
    public List<AlbumWithCount> findVisibleByArtist(int artistId) {
        return jdbc.sql(SELECT + VISIBLE + " AND a.artist_id = :artistId ORDER BY a.album_id DESC")
                .param("artistId", artistId)
                .query(ROW)
                .list();
    }

    /** Tên bắt đầu bằng từ khoá xếp trước. */
    public List<AlbumWithCount> search(String contains, String startsWith, int limit) {
        return jdbc.sql(SELECT + VISIBLE + """
                         AND a.title ILIKE :contains ESCAPE '!'
                        ORDER BY CASE WHEN a.title ILIKE :startsWith ESCAPE '!' THEN 0 ELSE 1 END,
                                 a.title, a.album_id
                        LIMIT :limit
                        """)
                .param("contains", contains)
                .param("startsWith", startsWith)
                .param("limit", limit)
                .query(ROW)
                .list();
    }

    // ---- đọc: admin (thấy cả album đã gỡ) ----------------------------------

    public boolean existsById(int id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM album WHERE album_id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public Page<AlbumWithCount> findForAdmin(String contains, boolean withRemoved, boolean withActive,
                                             Pageable pageable) {
        Map<String, Object> filter =
                Map.of("contains", contains, "withRemoved", withRemoved, "withActive", withActive);
        List<AlbumWithCount> content = jdbc.sql(SELECT + ADMIN_FILTER
                        + " ORDER BY a.album_id DESC LIMIT :limit OFFSET :offset")
                .params(filter)
                .param("limit", pageable.getPageSize())
                .param("offset", pageable.getOffset())
                .query(ROW)
                .list();
        return PageableExecutionUtils.getPage(content, pageable,
                () -> jdbc.sql("SELECT COUNT(*) FROM album a " + ADMIN_FILTER)
                        .params(filter).query(Long.class).single());
    }

    // ---- ghi ---------------------------------------------------------------

    /** Rule 7: artistId là người tạo và là chủ duy nhất. */
    public int insert(int artistId, String title, String coverKey) {
        return jdbc.sql("""
                        INSERT INTO album (artist_id, title, cover_url)
                        VALUES (:artistId, :title, :coverKey)
                        RETURNING album_id
                        """)
                .param("artistId", artistId)
                .param("title", title)
                .param("coverKey", coverKey)
                .query(Integer.class)
                .single();
    }

    /** title, coverKey null = giữ nguyên giá trị cũ. */
    public void update(int id, String title, String coverKey) {
        jdbc.sql("""
                        UPDATE album
                        SET title = COALESCE(:title, title), cover_url = COALESCE(:coverKey, cover_url)
                        WHERE album_id = :id
                        """)
                .param("title", title)
                .param("coverKey", coverKey)
                .param("id", id)
                .update();
    }

    /** Rule 28: soft delete. Gỡ lần hai không đổi admin đã gỡ đầu tiên. */
    public void remove(int id, int adminId) {
        jdbc.sql("UPDATE album SET removed_by = :adminId WHERE album_id = :id AND removed_by IS NULL")
                .param("adminId", adminId)
                .param("id", id)
                .update();
    }

    public void restore(int id) {
        jdbc.sql("UPDATE album SET removed_by = NULL WHERE album_id = :id")
                .param("id", id)
                .update();
    }
}
