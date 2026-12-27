package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Truy cập bảng artist bằng JDBC. */
@Repository
public class ArtistRepository {

    private static final String SELECT = "SELECT a.artist_id, a.artist_name, a.avatar_url, a.removed_by FROM artist a ";

    private static final String VISIBLE = " WHERE a.removed_by IS NULL ";

    private static final String ADMIN_FILTER = """
             WHERE a.artist_name ILIKE :contains ESCAPE '!'
               AND ((:withRemoved AND a.removed_by IS NOT NULL) OR (:withActive AND a.removed_by IS NULL))
            """;

    private static final RowMapper<Artist> ROW = (rs, i) -> {
        Artist a = new Artist();
        a.setId(rs.getInt("artist_id"));
        a.setName(rs.getString("artist_name"));
        a.setAvatarKey(rs.getString("avatar_url"));
        a.setRemovedBy(rs.getObject("removed_by", Integer.class));
        return a;
    };

    private final JdbcClient jdbc;

    public ArtistRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc: listener, artist ---------------------------------------------

    public boolean existsVisible(int id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM artist WHERE artist_id = :id AND removed_by IS NULL)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public Optional<Artist> findVisible(int id) {
        return jdbc.sql(SELECT + VISIBLE + " AND a.artist_id = :id")
                .param("id", id)
                .query(ROW)
                .optional();
    }

    /** Gọi với danh sách rỗng là lỗi SQL "IN ()": nơi gọi phải kiểm trước. */
    public List<Artist> findVisible(Collection<Integer> ids) {
        return jdbc.sql(SELECT + VISIBLE + " AND a.artist_id IN (:ids)")
                .param("ids", ids)
                .query(ROW)
                .list();
    }

    public Page<Artist> findVisible(Pageable pageable) {
        return page(VISIBLE, Map.of(), pageable);
    }

    /** Tên bắt đầu bằng từ khoá xếp trước. */
    public List<Artist> search(String contains, String startsWith, int limit) {
        return jdbc.sql(SELECT + VISIBLE + """
                         AND a.artist_name ILIKE :contains ESCAPE '!'
                        ORDER BY CASE WHEN a.artist_name ILIKE :startsWith ESCAPE '!' THEN 0 ELSE 1 END,
                                 a.artist_name, a.artist_id
                        LIMIT :limit
                        """)
                .param("contains", contains)
                .param("startsWith", startsWith)
                .param("limit", limit)
                .query(ROW)
                .list();
    }

    // ---- đọc: kể cả artist đã gỡ -------------------------------------------

    public Optional<Artist> findById(int id) {
        return jdbc.sql(SELECT + " WHERE a.artist_id = :id")
                .param("id", id)
                .query(ROW)
                .optional();
    }

    public boolean existsById(int id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM artist WHERE artist_id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    public Page<Artist> findForAdmin(String contains, boolean withRemoved, boolean withActive, Pageable pageable) {
        return page(ADMIN_FILTER,
                Map.of("contains", contains, "withRemoved", withRemoved, "withActive", withActive), pageable);
    }

    // ---- ghi ---------------------------------------------------------------

    /** Rule 4: hai request cùng lúc thì chỉ một request chèn được. Trả số dòng đã chèn (0 = đã có profile). */
    public int insertIfAbsent(int userId, String name) {
        return jdbc.sql("""
                        INSERT INTO artist (artist_id, artist_name) VALUES (:userId, :name)
                        ON CONFLICT (artist_id) DO NOTHING
                        """)
                .param("userId", userId)
                .param("name", name)
                .update();
    }

    /** name, avatarKey null = giữ nguyên giá trị cũ. */
    public void update(int id, String name, String avatarKey) {
        jdbc.sql("""
                        UPDATE artist
                        SET artist_name = COALESCE(:name, artist_name), avatar_url = COALESCE(:avatarKey, avatar_url)
                        WHERE artist_id = :id
                        """)
                .param("name", name)
                .param("avatarKey", avatarKey)
                .param("id", id)
                .update();
    }

    /** Rule 28: soft delete. Gỡ lần hai không đổi admin đã gỡ đầu tiên. */
    public void remove(int id, int adminId) {
        jdbc.sql("UPDATE artist SET removed_by = :adminId WHERE artist_id = :id AND removed_by IS NULL")
                .param("adminId", adminId)
                .param("id", id)
                .update();
    }

    public void restore(int id) {
        jdbc.sql("UPDATE artist SET removed_by = NULL WHERE artist_id = :id")
                .param("id", id)
                .update();
    }

    // ---- phân trang --------------------------------------------------------

    private Page<Artist> page(String where, Map<String, Object> params, Pageable pageable) {
        List<Artist> content = jdbc.sql(SELECT + where
                        + " ORDER BY a.artist_name, a.artist_id LIMIT :limit OFFSET :offset")
                .params(params)
                .param("limit", pageable.getPageSize())
                .param("offset", pageable.getOffset())
                .query(ROW)
                .list();
        return PageableExecutionUtils.getPage(content, pageable,
                () -> jdbc.sql("SELECT COUNT(*) FROM artist a " + where).params(params).query(Long.class).single());
    }
}
