package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.CatalogSearchApi;
import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.repository.AlbumRepository;
import com.musicplatform.catalog.repository.ArtistRepository;
import com.musicplatform.catalog.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Tên bắt đầu bằng từ khoá xếp trước, sau đó theo tên. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class CatalogSearchService implements CatalogSearchApi {

    private final SongRepository songs;
    private final ArtistRepository artists;
    private final AlbumRepository albums;
    private final CatalogMapper mapper;

    @Override
    public List<SongSummary> searchSongs(String keyword, int limit) {
        return mapper.toSummaries(songs.search(
                LikePattern.contains(keyword), LikePattern.startsWith(keyword), Limit.of(limit)));
    }

    @Override
    public List<ArtistSummary> searchArtists(String keyword, int limit) {
        return artists.search(LikePattern.contains(keyword), LikePattern.startsWith(keyword), Limit.of(limit))
                .stream().map(mapper::toSummary).toList();
    }

    @Override
    public List<AlbumSummary> searchAlbums(String keyword, int limit) {
        return albums.search(LikePattern.contains(keyword), LikePattern.startsWith(keyword), Limit.of(limit))
                .stream().map(mapper::toSummary).toList();
    }
}
