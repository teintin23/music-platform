package com.musicplatform.catalog.dto;

import com.musicplatform.catalog.api.dto.AlbumRef;
import com.musicplatform.catalog.api.dto.ArtistCredit;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.time.LocalDateTime;
import java.util.List;

public record SongDetail(int id, String title, int durationSec, String coverUrl, String audioUrl,
                         AlbumRef album, List<ArtistCredit> artists, LocalDateTime uploadedTime,
                         List<GenreDto> genres) {

    public static SongDetail of(SongSummary s, List<GenreDto> genres) {
        return new SongDetail(s.id(), s.title(), s.durationSec(), s.coverUrl(), s.audioUrl(),
                s.album(), s.artists(), s.uploadedTime(), genres);
    }
}
