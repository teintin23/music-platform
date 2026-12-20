package com.musicplatform.catalog.api;

import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * Đọc catalogue từ module khác. Mọi method bỏ qua item đã bị gỡ (Rule 28): bài bị gỡ,
 * bài thuộc album bị gỡ, bài có main artist bị gỡ.
 * Owner: [Linh]. Contract: docs/api/README.md §3.
 */
public interface CatalogQueryApi {

    /** User có artist profile còn hiệu lực hay không. */
    boolean isArtist(int userId);

    Optional<SongSummary> findSong(int songId);

    /** Id không tồn tại hoặc đã gỡ thì không có trong map. */
    Map<Integer, SongSummary> findSongs(Collection<Integer> songIds);

    /** Thời lượng (giây) của bài đang hiển thị; dùng cho Rule 12-13. */
    Optional<Integer> findDurationSec(int songId);

    /** Id không tồn tại hoặc đã gỡ thì không có trong map. */
    Map<Integer, ArtistSummary> findArtists(Collection<Integer> artistIds);
}

