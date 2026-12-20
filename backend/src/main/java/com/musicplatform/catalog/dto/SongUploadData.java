package com.musicplatform.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Part "data" của POST /api/studio/songs. Thời lượng và genre kiểm ở service để trả đúng mã lỗi. */
public record SongUploadData(@NotBlank @Size(max = 150) String title, @NotNull Integer durationSec,
                             List<Integer> genreIds, Integer albumId, List<Integer> featuredArtistIds) {
}
