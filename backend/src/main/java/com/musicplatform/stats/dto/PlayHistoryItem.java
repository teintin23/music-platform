package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

public record PlayHistoryItem(
    long playId,
    String startedTime,
    int secondListened,
    boolean isStream,
    SongSummary song
) {}
