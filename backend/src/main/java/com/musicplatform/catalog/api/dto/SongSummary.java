package com.musicplatform.catalog.api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SongSummary(
    int id,
    String title,
    int durationSec,
    String coverUrl,
    String audioUrl,
    AlbumRef album,
    List<ArtistCredit> artists,
    LocalDateTime uploadedTime
) {}
