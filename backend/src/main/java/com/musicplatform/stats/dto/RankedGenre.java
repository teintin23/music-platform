package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.GenreDto;

public record RankedGenre(GenreDto genre, long streams) {}
