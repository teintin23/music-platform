package com.musicplatform.library.api;

/**
 * Owner: [Hoàng Anh]. Trang artist (catalog — Linh) lấy số follower qua đây.
 * Implement ở S2-HA-01. Contract: docs/api/README.md §3.
 */
public interface FollowQueryApi {

    long countFollowers(int artistId);

    boolean isFollowing(int userId, int artistId);
}
