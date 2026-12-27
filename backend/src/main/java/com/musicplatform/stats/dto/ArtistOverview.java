package com.musicplatform.stats.dto;

import java.util.List;

public record ArtistOverview(
    String period,
    long totalStreams,
    long monthlyListeners,
    long followerCount,
    long newFollowers7d,
    long newFollowers30d,
    List<ChartPositionDto> chartPositions
) {}
