package com.musicplatform.catalog.api;

import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface CatalogQueryApi {

    boolean isArtist(int userId);

    Optional<SongSummary> findSong(int songId);

    Map<Integer, SongSummary> findSongs(Collection<Integer> songIds);

    Optional<Integer> findDurationSec(int songId);

    Map<Integer, ArtistSummary> findArtists(Collection<Integer> artistIds);
}

