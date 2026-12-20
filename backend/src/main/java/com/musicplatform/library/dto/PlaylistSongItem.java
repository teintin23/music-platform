package com.musicplatform.library.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

import java.time.LocalDateTime;

public record PlaylistSongItem(int position, LocalDateTime addedTime, SongSummary song) {
}
