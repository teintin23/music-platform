package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

public record TopSongAdmin(
    SongSummary song,
    long streams,
    long listeners,
    long totalListeningSec
) {}
