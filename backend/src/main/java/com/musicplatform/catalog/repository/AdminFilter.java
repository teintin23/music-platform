package com.musicplatform.catalog.repository;

/** Điều kiện lọc đã gỡ / chưa gỡ cho danh sách của admin; hằng số vì dùng trong @Query. */
final class AdminFilter {

    static final String SONG = " and ((:withRemoved = true and s.removedBy is not null)"
            + " or (:withActive = true and s.removedBy is null)) ";
    static final String ALBUM_OR_ARTIST = " and ((:withRemoved = true and a.removedBy is not null)"
            + " or (:withActive = true and a.removedBy is null)) ";

    private AdminFilter() {
    }
}
