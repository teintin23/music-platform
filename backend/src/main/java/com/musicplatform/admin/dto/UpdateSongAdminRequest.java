package com.musicplatform.admin.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Trường null = giữ nguyên. genreIds rỗng → catalog trả 400 GENRE_REQUIRED (Rule 5).
 * Contract: docs/api/admin.md.
 */
public record UpdateSongAdminRequest(
        @Size(min = 1, max = 150) String title,
        List<Integer> genreIds) {
}
