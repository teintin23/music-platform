package com.musicplatform.catalog.api.dto;

public record AlbumSummary(int id, String title, String coverUrl, ArtistSummary artist, int songCount) {
}
