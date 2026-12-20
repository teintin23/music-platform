package com.musicplatform.library.dto;

import jakarta.validation.constraints.NotNull;

public record AddSongRequest(@NotNull Integer songId) {
}
