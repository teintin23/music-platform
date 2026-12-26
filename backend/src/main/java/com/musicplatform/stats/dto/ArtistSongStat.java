package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

public record ArtistSongStat(
    SongSummary song,
    long streams,
    long previousStreams,
    int rank,
    Integer previousRank
) {}
