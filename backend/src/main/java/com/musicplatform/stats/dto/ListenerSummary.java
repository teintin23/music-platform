package com.musicplatform.stats.dto;

import java.util.List;

public record ListenerSummary(
    String period,
    long totalStreams,
    long totalListeningSec,
    List<RankedSong> topSongs,
    List<RankedArtist> topArtists,
    List<RankedGenre> topGenres,
    Integer listenerChartRank
) {}
