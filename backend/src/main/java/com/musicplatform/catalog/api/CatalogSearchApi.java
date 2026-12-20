package com.musicplatform.catalog.api;

import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.util.List;

/**
 * Tìm theo tên, không phân biệt hoa thường, bỏ item đã gỡ (Rule 28). Module search gọi qua đây.
 * Owner: [Linh]. Contract: docs/api/catalog.md.
 */
public interface CatalogSearchApi {

    List<SongSummary> searchSongs(String keyword, int limit);

    List<ArtistSummary> searchArtists(String keyword, int limit);

    List<AlbumSummary> searchAlbums(String keyword, int limit);
}
