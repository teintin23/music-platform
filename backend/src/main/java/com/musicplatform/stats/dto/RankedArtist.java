package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.ArtistSummary;

public record RankedArtist(ArtistSummary artist, long streams) {}
