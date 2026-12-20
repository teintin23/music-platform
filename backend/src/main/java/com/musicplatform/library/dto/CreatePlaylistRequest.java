package com.musicplatform.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** name 1-100; isPublic mặc định false (Rule 15). Contract: docs/api/library.md. */
public record CreatePlaylistRequest(@NotBlank @Size(max = 100) String name, Boolean isPublic) {
}
