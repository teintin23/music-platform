package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

public record ChartPositionDto(
    String type,       // "song" or "artist"
    String period,
    int rank,
    SongSummary song   // null if type is "artist"
) {}
