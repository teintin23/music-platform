package com.musicplatform.catalog.api.dto;

/** role: "main" | "featured" (Rule 9). */
public record ArtistCredit(int id, String name, String role) {
}
