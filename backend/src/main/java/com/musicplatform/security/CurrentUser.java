package com.musicplatform.security;

/**
 * Người dùng đang đăng nhập, lấy từ JWT (claims: sub, username, role).
 * Owner: [Hoàng Anh]. Contract: docs/api/README.md §3.
 */
public record CurrentUser(int id, String username, String role) {

    public static final String ROLE_LISTENER = "listener";
    public static final String ROLE_ADMIN = "admin";

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
