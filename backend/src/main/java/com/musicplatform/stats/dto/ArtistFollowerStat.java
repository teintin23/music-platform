package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.ArtistSummary;

public record ArtistFollowerStat(
    ArtistSummary artist,
    long followerCount,
    long newFollowers7d,
    long newFollowers30d
) {}