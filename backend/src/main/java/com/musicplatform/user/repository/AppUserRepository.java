package com.musicplatform.user.repository;

import com.musicplatform.user.entity.AppUser;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Truy cập bảng app_user bằng JDBC (JdbcClient của Spring, chạy trên driver pgJDBC).
 * Tham số dạng :ten được JDBC điền giá trị qua PreparedStatement (chống SQL injection).
 * Rule 2: username, email duy nhất, so không phân biệt hoa thường. Rule 3: chỉ lưu chuỗi băm BCrypt.
 */
@Repository
public class AppUserRepository {

    private static final String COLUMNS = "user_id, username, email, password_hash, role, created_time";

    private static final RowMapper<AppUser> ROW = (rs, i) -> {
        AppUser u = new AppUser();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        u.setCreatedTime(rs.getObject("created_time", LocalDateTime.class));
        return u;
    };

    private final JdbcClient jdbc;

    public AppUserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // ---- đọc ---------------------------------------------------------------

    public Optional<AppUser> findById(int userId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM app_user WHERE user_id = :userId")
                .param("userId", userId)
                .query(ROW)
                .optional();
    }

    /** Nhiều user một lần (tên chủ playlist...). Gọi với danh sách rỗng là lỗi SQL "IN ()": kiểm trước. */
    public List<AppUser> findAllById(Collection<Integer> userIds) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM app_user WHERE user_id IN (:userIds)")
                .param("userIds", userIds)
                .query(ROW)
                .list();
    }

    /** Đăng nhập bằng username. */
    public Optional<AppUser> findByUsernameIgnoreCase(String username) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM app_user WHERE upper(username) = upper(:username)")
                .param("username", username)
                .query(ROW)
                .optional();
    }

    /** Đăng nhập bằng email. */
    public Optional<AppUser> findByEmailIgnoreCase(String email) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM app_user WHERE upper(email) = upper(:email)")
                .param("email", email)
                .query(ROW)
                .optional();
    }

    /** Rule 2, lúc đăng ký. */
    public boolean existsByUsernameIgnoreCase(String username) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM app_user WHERE upper(username) = upper(:username))")
                .param("username", username)
                .query(Boolean.class)
                .single();
    }

    /** Rule 2, lúc đăng ký. */
    public boolean existsByEmailIgnoreCase(String email) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM app_user WHERE upper(email) = upper(:email))")
                .param("email", email)
                .query(Boolean.class)
                .single();
    }

    /** Rule 2, lúc đổi username: chỉ tính trùng với người KHÁC. */
    public boolean existsByUsernameIgnoreCaseAndUserIdNot(String username, int userId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM app_user
                                       WHERE upper(username) = upper(:username) AND user_id <> :userId)
                        """)
                .param("username", username)
                .param("userId", userId)
                .query(Boolean.class)
                .single();
    }

    /** Rule 2, lúc đổi email: chỉ tính trùng với người KHÁC. */
    public boolean existsByEmailIgnoreCaseAndUserIdNot(String email, int userId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM app_user
                                       WHERE upper(email) = upper(:email) AND user_id <> :userId)
                        """)
                .param("email", email)
                .param("userId", userId)
                .query(Boolean.class)
                .single();
    }

    // ---- ghi ---------------------------------------------------------------

    /** Đăng ký. created_time lấy DEFAULT now() của bảng; RETURNING trả id và thời điểm vừa tạo. */
    public AppUser insert(String username, String email, String passwordHash, String role) {
        return jdbc.sql("INSERT INTO app_user (username, email, password_hash, role) "
                        + "VALUES (:username, :email, :passwordHash, :role) "
                        + "RETURNING " + COLUMNS)
                .param("username", username)
                .param("email", email)
                .param("passwordHash", passwordHash)
                .param("role", role)
                .query(ROW)
                .single();
    }

    public void updateUsername(int userId, String username) {
        jdbc.sql("UPDATE app_user SET username = :username WHERE user_id = :userId")
                .param("username", username)
                .param("userId", userId)
                .update();
    }

    public void updateEmail(int userId, String email) {
        jdbc.sql("UPDATE app_user SET email = :email WHERE user_id = :userId")
                .param("email", email)
                .param("userId", userId)
                .update();
    }

    /** Rule 3: chỉ nhận chuỗi băm. */
    public void updatePasswordHash(int userId, String passwordHash) {
        jdbc.sql("UPDATE app_user SET password_hash = :passwordHash WHERE user_id = :userId")
                .param("passwordHash", passwordHash)
                .param("userId", userId)
                .update();
    }
}
