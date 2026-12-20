package com.musicplatform.catalog.api.dto;

import java.time.LocalDateTime;
import java.util.List;

/** coverUrl: ảnh bài, không có thì ảnh album. artists: main đứng đầu (Rule 9). album null = single (Rule 6). */
public record SongSummary(int id, String title, int durationSec, String coverUrl, String audioUrl,
                          AlbumRef album, List<ArtistCredit> artists, LocalDateTime uploadedTime) {
}
