package com.musicplatform.search.dto;

import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.util.List;

public record SearchResponse(List<SongSummary> songs, List<ArtistSummary> artists, List<AlbumSummary> albums) {
}
