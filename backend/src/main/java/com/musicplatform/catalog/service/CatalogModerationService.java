package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.CatalogModerationApi;
import com.musicplatform.catalog.api.dto.AdminAlbumRow;
import com.musicplatform.catalog.api.dto.AdminArtistRow;
import com.musicplatform.catalog.api.dto.AdminSongRow;
import com.musicplatform.catalog.api.dto.GenreAdminRow;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.entity.Album;
import com.musicplatform.catalog.entity.Artist;
import com.musicplatform.catalog.entity.Genre;
import com.musicplatform.catalog.entity.Song;
import com.musicplatform.catalog.repository.AlbumRepository;
import com.musicplatform.catalog.repository.ArtistRepository;
import com.musicplatform.catalog.repository.GenreRepository;
import com.musicplatform.catalog.repository.SongGenreRepository;
import com.musicplatform.catalog.repository.SongRepository;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Kiểm duyệt catalogue cho admin (spec 2.9, 4.2). Rules 5, 11, 28. */
@Service
@RequiredArgsConstructor
@Transactional
class CatalogModerationService implements CatalogModerationApi {

    private final SongRepository songs;
    private final AlbumRepository albums;
    private final ArtistRepository artists;
    private final GenreRepository genres;
    private final SongGenreRepository songGenres;
    private final CatalogMapper mapper;
    private final UserQueryApi users;

    // ------------------------------------------------------------------ list

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminSongRow> listSongs(String q, Boolean removed, int page, int size) {
        Page<Song> found = songs.findForAdmin(LikePattern.contains(q), includeRemoved(removed), includeActive(removed),
                CatalogBrowseService.pageable(page, size));
        List<Song> content = found.getContent();
        List<SongSummary> summaries = mapper.toSummaries(content);
        Map<Integer, List<GenreDto>> genresBySong = mapper.genresOf(content.stream().map(Song::getId).toList());
        List<AdminSongRow> rows = new ArrayList<>();
        for (int i = 0; i < content.size(); i++) {
            Song song = content.get(i);
            rows.add(new AdminSongRow(summaries.get(i), genresBySong.getOrDefault(song.getId(), List.of()),
                    song.getRemovedBy(), iso(song.getRemovedTime())));
        }
        return new PageResponse<>(rows, found.getNumber(), found.getSize(), found.getTotalElements(),
                found.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminAlbumRow> listAlbums(String q, Boolean removed, int page, int size) {
        return PageResponse.from(
                albums.findForAdmin(LikePattern.contains(q), includeRemoved(removed), includeActive(removed),
                        CatalogBrowseService.pageable(page, size)),
                row -> new AdminAlbumRow(mapper.toSummary(row), row.getAlbum().getRemovedBy(),
                        iso(row.getAlbum().getRemovedTime())));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminArtistRow> listArtists(String q, Boolean removed, int page, int size) {
        Page<Artist> found = artists.findForAdmin(LikePattern.contains(q), includeRemoved(removed),
                includeActive(removed), CatalogBrowseService.pageable(page, size));
        Map<Integer, UserSummary> owners = users.findByIds(found.getContent().stream().map(Artist::getId).toList());
        return PageResponse.from(found, a -> {
            UserSummary owner = owners.get(a.getId());
            return new AdminArtistRow(mapper.toSummary(a), owner == null ? null : owner.username(),
                    a.getRemovedBy(), iso(a.getRemovedTime()));
        });
    }

    // ------------------------------------------------------------------ edit

    @Override
    public void updateSong(int songId, String title, List<Integer> genreIds) {
        Song song = require(songs, "Song", songId);
        if (title != null) {
            song.setTitle(Texts.require(title, Texts.SONG_TITLE_MAX, "title"));
        }
        if (genreIds != null) {
            Set<Integer> ids = StudioService.distinct(genreIds);
            GenreRules.requireExisting(genres, ids);                                   // Rule 5
            songGenres.deleteBySongId(songId);
            ids.forEach(g -> songGenres.insert(songId, g));
        }
    }

    @Override
    public void updateAlbum(int albumId, String title) {
        Album album = require(albums, "Album", albumId);
        if (title != null) {
            album.setTitle(Texts.require(title, Texts.ALBUM_TITLE_MAX, "title"));
        }
    }

    @Override
    public void updateArtist(int artistId, String artistName) {
        Artist artist = require(artists, "Artist", artistId);
        if (artistName != null) {
            artist.setName(Texts.require(artistName, Texts.ARTIST_NAME_MAX, "artistName"));
        }
    }

    // ------------------------------------------------------ remove / restore (Rule 28)

    @Override
    public void removeSong(int songId, int adminId) {
        require(songs, "Song", songId);
        songs.remove(songId, adminId);
    }

    @Override
    public void restoreSong(int songId) {
        require(songs, "Song", songId);
        songs.restore(songId);
    }

    @Override
    public void removeAlbum(int albumId, int adminId) {
        require(albums, "Album", albumId);
        albums.remove(albumId, adminId);
    }

    @Override
    public void restoreAlbum(int albumId) {
        require(albums, "Album", albumId);
        albums.restore(albumId);
    }

    @Override
    public void removeArtist(int artistId, int adminId) {
        require(artists, "Artist", artistId);
        artists.remove(artistId, adminId);
    }

    @Override
    public void restoreArtist(int artistId) {
        require(artists, "Artist", artistId);
        artists.restore(artistId);
    }

    // --------------------------------------------------------------- genres (Rule 11)

    @Override
    @Transactional(readOnly = true)
    public List<GenreAdminRow> listGenres() {
        return genres.findAllWithSongCount().stream()
                .map(g -> new GenreAdminRow(g.getId(), g.getName(), g.getSongCount()))
                .toList();
    }

    @Override
    public GenreDto createGenre(String name) {
        String genreName = Texts.require(name, Texts.GENRE_NAME_MAX, "name");
        if (genres.existsByNameIgnoreCase(genreName)) {
            throw new ApiException(ErrorCode.GENRE_NAME_TAKEN);
        }
        return save(new Genre(genreName));
    }

    @Override
    public GenreDto renameGenre(int genreId, String name) {
        Genre genre = require(genres, "Genre", genreId);
        String genreName = Texts.require(name, Texts.GENRE_NAME_MAX, "name");
        if (genres.existsByNameIgnoreCaseAndIdNot(genreName, genreId)) {
            throw new ApiException(ErrorCode.GENRE_NAME_TAKEN);
        }
        genre.setName(genreName);
        return save(genre);
    }

    @Override
    public void deleteGenre(int genreId) {
        Genre genre = require(genres, "Genre", genreId);
        if (songGenres.existsByGenreId(genreId)) {
            throw new ApiException(ErrorCode.GENRE_IN_USE);
        }
        try {
            genres.delete(genre);
            genres.flush();
        } catch (DataIntegrityViolationException e) {       // vừa có bài dùng genre này
            throw new ApiException(ErrorCode.GENRE_IN_USE);
        }
    }

    // --------------------------------------------------------------- helpers

    private GenreDto save(Genre genre) {
        try {
            Genre saved = genres.saveAndFlush(genre);
            return new GenreDto(saved.getId(), saved.getName());
        } catch (DataIntegrityViolationException e) {       // request khác vừa tạo cùng tên
            throw new ApiException(ErrorCode.GENRE_NAME_TAKEN);
        }
    }

    private static <T> T require(JpaRepository<T, Integer> repository, String what, int id) {
        return repository.findById(id).orElseThrow(() -> CatalogBrowseService.notFound(what, id));
    }

    private static boolean includeRemoved(Boolean removed) {
        return removed == null || removed;
    }

    private static boolean includeActive(Boolean removed) {
        return removed == null || !removed;
    }

    private static String iso(LocalDateTime time) {
        return time == null ? null : DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(time);
    }
}
