package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

public record RankedSong(SongSummary song, long streams) {}
