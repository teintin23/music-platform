package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.dto.AlbumDetail;
import com.musicplatform.catalog.dto.ArtistDetail;
import com.musicplatform.catalog.dto.GenreWithCount;
import com.musicplatform.catalog.dto.SongDetail;
import com.musicplatform.catalog.entity.Artist;
import com.musicplatform.catalog.entity.Song;
import com.musicplatform.catalog.entity.SongArtist;
import com.musicplatform.catalog.repository.AlbumRepository;
import com.musicplatform.catalog.repository.ArtistRepository;
import com.musicplatform.catalog.repository.GenreRepository;
import com.musicplatform.catalog.repository.SongRepository;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.library.api.FollowQueryApi;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.partitioningBy;

/** Trang khám phá công khai (spec 2.3, 4.4). Chỉ trả item chưa bị gỡ (Rule 28). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogBrowseService {

    private final SongRepository songs;
    private final AlbumRepository albums;
    private final ArtistRepository artists;
    private final GenreRepository genres;
    private final CatalogMapper mapper;
    /** Module library chưa có implementation (S2-HA-01) thì số follower là 0. */
    private final ObjectProvider<FollowQueryApi> follows;

    public PageResponse<SongSummary> newestSongs(Integer page, Integer size) {
        return toSongPage(songs.findNewest(pageable(page, size)));
    }

    public SongDetail song(int songId) {
        SongSummary song = mapper.toSummaries(songs.findVisible(List.of(songId))).stream().findFirst()
                .orElseThrow(() -> notFound("Song", songId));
        return SongDetail.of(song, mapper.genresOf(List.of(songId)).getOrDefault(songId, List.of()));
    }

    public List<GenreWithCount> genres() {
        return genres.findAllWithVisibleSongCount().stream()
                .map(g -> new GenreWithCount(g.getId(), g.getName(), g.getSongCount()))
                .toList();
    }

    public PageResponse<SongSummary> songsByGenre(int genreId, Integer page, Integer size) {
        if (!genres.existsById(genreId)) {
            throw notFound("Genre", genreId);
        }
        return toSongPage(songs.findByGenre(genreId, pageable(page, size)));
    }

    public PageResponse<ArtistSummary> artists(Integer page, Integer size) {
        return PageResponse.from(artists.findVisible(pageable(page, size)), mapper::toSummary);
    }

    public ArtistDetail artist(int artistId) {
        Artist artist = artists.findByIdAndRemovedTimeIsNull(artistId)
                .orElseThrow(() -> notFound("Artist", artistId));
        ArtistSummary summary = mapper.toSummary(artist);
        FollowQueryApi followApi = follows.getIfAvailable();
        List<AlbumSummary> ownAlbums = albums.findVisibleByArtist(artistId).stream().map(mapper::toSummary).toList();
        Map<Boolean, List<SongSummary>> byMain = mapper.toSummaries(songs.findSinglesAndAppearances(artistId)).stream()
                .collect(partitioningBy(s -> isMain(s, artistId)));
        return new ArtistDetail(artistId, summary.name(), summary.avatarUrl(),
                followApi == null ? 0 : followApi.countFollowers(artistId),
                ownAlbums, byMain.get(true), byMain.get(false));
    }

    public AlbumDetail album(int albumId) {
        AlbumSummary album = albums.findVisible(albumId).map(mapper::toSummary)
                .orElseThrow(() -> notFound("Album", albumId));
        return new AlbumDetail(album.id(), album.title(), album.coverUrl(), album.artist(), album.songCount(),
                mapper.toSummaries(songs.findByAlbum(albumId)));
    }

    private static boolean isMain(SongSummary song, int artistId) {
        return song.artists().stream().anyMatch(a -> a.id() == artistId && SongArtist.MAIN.equals(a.role()));
    }

    private PageResponse<SongSummary> toSongPage(Page<Song> page) {
        return new PageResponse<>(mapper.toSummaries(page.getContent()), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    static Pageable pageable(Integer page, Integer size) {
        return PageRequest.of(PageResponse.clampPage(page), PageResponse.clampSize(size));
    }

    static ApiException notFound(String what, int id) {
        return new ApiException(ErrorCode.NOT_FOUND, what + " " + id + " not found");
    }
}
