package com.musicplatform.stats.dto;

public record ArtistFollowerStat(
    int artistId,
    String artistName,
    long followerCount,
    long newFollowers7d
) {}
