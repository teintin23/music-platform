package com.musicplatform.library.dto;

import com.musicplatform.catalog.api.dto.SongSummary;

import java.time.LocalDateTime;

public record LikedSongItem(LocalDateTime likedTime, SongSummary song) {
}
