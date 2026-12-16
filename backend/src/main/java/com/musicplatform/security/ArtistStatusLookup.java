package com.musicplatform.security;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Kiểm tra user có artist profile (còn hiệu lực) hay không.
 *
 * TẠM THỜI đọc thẳng bảng artist (chỉ đọc) vì catalog.api.CatalogQueryApi (Linh, S1-L-01) chưa có.
 * TODO(Hoàng Anh): khi CatalogQueryApi merge, thay thân hàm bằng catalogQueryApi.isArtist(userId)
 * và bỏ JdbcClient — chỉ sửa file này, không ai khác phải đổi gì.
 */
@Component
public class ArtistStatusLookup {

    private final JdbcClient jdbc;

    public ArtistStatusLookup(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean isArtist(int userId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM artist WHERE artist_id = ? AND removed_time IS NULL)")
                .param(userId)
                .query(Boolean.class)
                .single();
    }
}
