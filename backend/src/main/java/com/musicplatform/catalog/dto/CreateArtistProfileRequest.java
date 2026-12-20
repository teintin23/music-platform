package com.musicplatform.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateArtistProfileRequest(@NotBlank @Size(max = 100) String artistName) {
}
