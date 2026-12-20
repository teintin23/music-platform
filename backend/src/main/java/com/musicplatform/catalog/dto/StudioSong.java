package com.musicplatform.catalog.dto;

import com.musicplatform.catalog.api.dto.AlbumRef;
import com.musicplatform.catalog.api.dto.ArtistCredit;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.catalog.api.dto.SongSummary;

import java.time.LocalDateTime;
import java.util.List;

public record StudioSong(int id, String title, int durationSec, String coverUrl, String audioUrl,
                         AlbumRef album, List<ArtistCredit> artists, LocalDateTime uploadedTime,
                         List<GenreDto> genres, long streamCount) {

    public static StudioSong of(SongSummary s, List<GenreDto> genres, long streamCount) {
        return new StudioSong(s.id(), s.title(), s.durationSec(), s.coverUrl(), s.audioUrl(),
                s.album(), s.artists(), s.uploadedTime(), genres, streamCount);
    }
}
