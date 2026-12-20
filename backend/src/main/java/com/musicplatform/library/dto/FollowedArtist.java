package com.musicplatform.library.dto;

import com.musicplatform.catalog.api.dto.ArtistSummary;

import java.time.LocalDateTime;

public record FollowedArtist(ArtistSummary artist, LocalDateTime followedTime) {
}
