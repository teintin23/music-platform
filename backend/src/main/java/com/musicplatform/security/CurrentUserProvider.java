package com.musicplatform.security;

import java.util.Optional;

/**
 * Cách DUY NHẤT để module khác biết ai đang gọi API. Inject vào controller/service.
 * Không đọc SecurityContextHolder, không tự parse JWT.
 * Owner: [Hoàng Anh]. Contract: docs/api/README.md §3.
 */
public interface CurrentUserProvider {

    /** User hiện tại; ném ApiException(UNAUTHORIZED) nếu chưa đăng nhập. */
    CurrentUser require();

    /** Dùng cho endpoint public muốn biết user (nếu có token hợp lệ). */
    Optional<CurrentUser> find();

    /** Trả artistId (= userId); ném ApiException(NOT_AN_ARTIST) nếu user chưa có artist profile. */
    int requireArtist();

    /** Ném ApiException(FORBIDDEN) nếu user không phải admin. */
    void requireAdmin();
}
