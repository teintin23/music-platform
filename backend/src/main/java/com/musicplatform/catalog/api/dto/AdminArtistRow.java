package com.musicplatform.catalog.api.dto;

public record AdminArtistRow(ArtistSummary artist, String username, Integer removedBy, String removedTime) {
}
