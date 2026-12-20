package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.repository.ArtistRepository;
import com.musicplatform.catalog.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class CatalogQueryService implements CatalogQueryApi {

    private final SongRepository songs;
    private final ArtistRepository artists;
    private final CatalogMapper mapper;

    @Override
    public boolean isArtist(int userId) {
        return artists.existsByIdAndRemovedTimeIsNull(userId);
    }

    @Override
    public Optional<SongSummary> findSong(int songId) {
        return Optional.ofNullable(findSongs(List.of(songId)).get(songId));
    }

    @Override
    public Map<Integer, SongSummary> findSongs(Collection<Integer> songIds) {
        if (songIds == null || songIds.isEmpty()) {
            return Map.of();
        }
        return mapper.toSummaries(songs.findVisible(songIds)).stream()
                .collect(toMap(SongSummary::id, Function.identity()));
    }

    @Override
    public Optional<Integer> findDurationSec(int songId) {
        return songs.findVisibleDuration(songId);
    }

    @Override
    public Map<Integer, ArtistSummary> findArtists(Collection<Integer> artistIds) {
        if (artistIds == null || artistIds.isEmpty()) {
            return Map.of();
        }
        return artists.findByIdInAndRemovedTimeIsNull(artistIds).stream()
                .map(mapper::toSummary)
                .collect(toMap(ArtistSummary::id, Function.identity()));
    }
}
