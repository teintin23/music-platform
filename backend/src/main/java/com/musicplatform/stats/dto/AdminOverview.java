package com.musicplatform.stats.dto;

public record AdminOverview(
    Period period,
    long totalUsers,
    long totalSongs,
    long totalPlays,
    long totalStreams,
    long dailyActiveUsers
) {
    public record Period(String from, String to) {}
}
