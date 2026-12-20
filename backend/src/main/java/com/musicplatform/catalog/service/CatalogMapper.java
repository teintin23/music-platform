package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.dto.AlbumRef;
import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.ArtistCredit;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.entity.Album;
import com.musicplatform.catalog.entity.Artist;
import com.musicplatform.catalog.entity.Song;
import com.musicplatform.catalog.repository.AlbumWithCount;
import com.musicplatform.catalog.repository.SongArtistRepository;
import com.musicplatform.catalog.repository.SongGenreRepository;
import com.musicplatform.storage.service.FileStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toList;

/** Entity → DTO. Credit và genre lấy theo lô: 1 query cho cả danh sách bài. */
@Component
@RequiredArgsConstructor
class CatalogMapper {

    private final SongArtistRepository songArtists;
    private final SongGenreRepository songGenres;
    private final FileStorage storage;

    /** Giữ nguyên thứ tự. Album của bài phải được fetch sẵn. */
    List<SongSummary> toSummaries(List<Song> songs) {
        if (songs.isEmpty()) {
            return List.of();
        }
        Map<Integer, List<ArtistCredit>> credits = songArtists.findCredits(songs.stream().map(Song::getId).toList())
                .stream()
                .collect(groupingBy(c -> c.getSongId(), mapping(
                        c -> new ArtistCredit(c.getArtistId(), c.getArtist().getName(), c.getCreditRole()), toList())));
        return songs.stream().map(s -> toSummary(s, credits.getOrDefault(s.getId(), List.of()))).toList();
    }

    Map<Integer, List<GenreDto>> genresOf(Collection<Integer> songIds) {
        if (songIds.isEmpty()) {
            return Map.of();
        }
        return songGenres.findWithGenre(songIds).stream()
                .collect(groupingBy(sg -> sg.getSongId(), mapping(
                        sg -> new GenreDto(sg.getGenreId(), sg.getGenre().getName()), toList())));
    }

    ArtistSummary toSummary(Artist a) {
        return new ArtistSummary(a.getId(), a.getName(), url(a.getAvatarKey()));
    }

    AlbumSummary toSummary(AlbumWithCount row) {
        Album a = row.getAlbum();
        return new AlbumSummary(a.getId(), a.getTitle(), url(a.getCoverKey()), toSummary(a.getArtist()),
                (int) row.getSongCount());
    }

    private SongSummary toSummary(Song s, List<ArtistCredit> artists) {
        Album album = s.getAlbum();
        String cover = s.getCoverKey() == null && album != null ? album.getCoverKey() : s.getCoverKey();
        return new SongSummary(s.getId(), s.getTitle(), s.getDuration(), url(cover), url(s.getFileKey()),
                album == null ? null : new AlbumRef(album.getId(), album.getTitle()), artists, s.getUploadedTime());
    }

    private String url(String key) {
        return key == null || MediaUploader.isExternalUrl(key) ? key : storage.presignedGetUrl(key);
    }
}
