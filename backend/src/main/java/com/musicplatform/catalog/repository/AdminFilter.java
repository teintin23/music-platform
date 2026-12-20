package com.musicplatform.catalog.repository;

/** Điều kiện lọc đã gỡ / chưa gỡ cho danh sách của admin; hằng số vì dùng trong @Query. */
final class AdminFilter {

    static final String SONG = " and ((:withRemoved = true and s.removedTime is not null)"
            + " or (:withActive = true and s.removedTime is null)) ";
    static final String ALBUM_OR_ARTIST = " and ((:withRemoved = true and a.removedTime is not null)"
            + " or (:withActive = true and a.removedTime is null)) ";

    private AdminFilter() {
    }
}
