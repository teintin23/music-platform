package com.musicplatform.library.dto;

import jakarta.validation.constraints.Size;

/** Trường null = giữ nguyên. Contract: docs/api/library.md. */
public record UpdatePlaylistRequest(@Size(max = 100) String name, Boolean isPublic) {
}
