package com.musicplatform.playback.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RecordPlayRequest(
        @NotNull Integer songId,
        @NotNull String startedTime, // ISO-8601 local, vd: "2026-12-14T10:00:00"
        @NotNull @Min(0) Integer secondListened
) {}
