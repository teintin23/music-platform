package com.musicplatform.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Tên genre 1-50 ký tự, không trùng (Rule 11, catalog kiểm trùng). Contract: docs/api/admin.md. */
public record GenreRequest(@NotBlank @Size(max = 50) String name) {
}
