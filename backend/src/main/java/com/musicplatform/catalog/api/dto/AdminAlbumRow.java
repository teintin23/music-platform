package com.musicplatform.catalog.api.dto;

public record AdminAlbumRow(AlbumSummary album, Integer removedBy, String removedTime) {
}
