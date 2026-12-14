package com.musicplatform.playback.dto;

public record RecordPlayResponse(
        Long playId,
        boolean isStream
) {}