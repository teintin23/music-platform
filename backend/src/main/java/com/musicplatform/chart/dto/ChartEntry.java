package com.musicplatform.chart.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.user.api.dto.UserSummary;

import java.time.LocalDateTime;

public record ChartEntry(
    int rank,
    Integer previousRank,
    String movement,
    int totalStream,
    Integer distinctListener,
    int totalListeningTime,
    LocalDateTime reachedTime,

    @JsonInclude(JsonInclude.Include.NON_NULL)
    SongSummary song,

    @JsonInclude(JsonInclude.Include.NON_NULL)
    ArtistSummary artist,

    @JsonInclude(JsonInclude.Include.NON_NULL)
    UserSummary user
) {}
