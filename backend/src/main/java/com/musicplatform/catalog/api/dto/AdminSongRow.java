package com.musicplatform.catalog.api.dto;

import java.util.List;

public record AdminSongRow(SongSummary song, List<GenreDto> genres, Integer removedBy, String removedTime) {
}
