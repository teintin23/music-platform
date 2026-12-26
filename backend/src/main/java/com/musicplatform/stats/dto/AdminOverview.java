package com.musicplatform.stats.dto;

public record AdminOverview(
    long totalSongs,
    long totalUsers,
    long totalArtists,
    long streamsToday
) {}
