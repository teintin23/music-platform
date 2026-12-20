package com.musicplatform.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Contract: docs/api/admin.md. */
public record UpdateArtistAdminRequest(@NotBlank @Size(max = 100) String artistName) {
}
