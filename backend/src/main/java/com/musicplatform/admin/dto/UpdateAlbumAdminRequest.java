package com.musicplatform.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Contract: docs/api/admin.md. */
public record UpdateAlbumAdminRequest(@NotBlank @Size(max = 150) String title) {
}
