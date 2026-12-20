package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.dto.AlbumSummary;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.dto.SongDetail;
import com.musicplatform.catalog.dto.SongUploadData;
import com.musicplatform.catalog.dto.StudioSong;
import com.musicplatform.catalog.dto.UpdateSongRequest;
import com.musicplatform.catalog.entity.Album;
import com.musicplatform.catalog.entity.Song;
import com.musicplatform.catalog.entity.SongArtist;
import com.musicplatform.catalog.repository.AlbumRepository;
import com.musicplatform.catalog.repository.AlbumWithCount;
import com.musicplatform.catalog.repository.ArtistRepository;
import com.musicplatform.catalog.repository.GenreRepository;
import com.musicplatform.catalog.repository.SongArtistRepository;
import com.musicplatform.catalog.repository.SongGenreRepository;
import com.musicplatform.catalog.repository.SongRepository;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.playback.api.PlaybackQueryApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Artist workspace: bài và album của chính mình (spec 2.2, 4.3). Rules 5-10. */
@Service
@RequiredArgsConstructor
public class StudioService {

    static final int MIN_DURATION_SEC = 15;
    static final int MAX_DURATION_SEC = 30;

    private final SongRepository songs;
    private final AlbumRepository albums;
    private final ArtistRepository artists;
    private final GenreRepository genres;
    private final SongArtistRepository songArtists;
    private final SongGenreRepository songGenres;
    private final CatalogBrowseService browse;
    private final CatalogMapper mapper;
    private final MediaUploader media;
    private final PlaybackQueryApi playback;
    private final TransactionTemplate tx;

    // ----------------------------------------------------------------- songs

    /** Mọi bài mình được credit (main hoặc featured), mới nhất trước. */
    @Transactional(readOnly = true)
    public List<StudioSong> mySongs(int artistId) {
        List<SongSummary> mine = mapper.toSummaries(songs.findCredited(artistId));
        List<Integer> ids = mine.stream().map(SongSummary::id).toList();
        Map<Integer, List<GenreDto>> genresBySong = mapper.genresOf(ids);
        Map<Integer, Long> streams = playback.countStreams(ids);                       // Rule 13
        return mine.stream()
                .map(s -> StudioSong.of(s, genresBySong.getOrDefault(s.id(), List.of()),
                        streams.getOrDefault(s.id(), 0L)))
                .toList();
    }

    /**
     * Kiểm tra hết trước khi đưa file lên storage, rồi ghi song + credit + genre trong 1 transaction.
     * Không đặt @Transactional ở đây: trigger deferred (Rule 5, 8, 9) chỉ chạy lúc COMMIT, nên phần dọn
     * file phải bao ngoài cả lệnh commit.
     */
    public SongDetail upload(int artistId, SongUploadData data, MultipartFile file, MultipartFile cover) {
        String title = Texts.require(data.title(), Texts.SONG_TITLE_MAX, "title");
        if (data.durationSec() < MIN_DURATION_SEC || data.durationSec() > MAX_DURATION_SEC) {
            throw new ApiException(ErrorCode.DURATION_OUT_OF_RANGE);
        }
        Set<Integer> genreIds = requireGenres(data.genreIds());
        Set<Integer> featuredIds = requireFeatured(artistId, data.featuredArtistIds());
        media.checkAudio(file);
        media.checkImage(cover, MediaUploader.MAX_COVER_BYTES, "cover");
        Album album = data.albumId() == null ? null : requireOwnAlbum(artistId, data.albumId());

        List<String> stored = new ArrayList<>();
        try {
            String fileKey = media.store("songs", file);
            stored.add(fileKey);
            String coverKey = media.store("covers", cover);
            stored.add(coverKey);
            Integer songId = tx.execute(status -> {
                Song song = new Song();
                song.setTitle(title);
                song.setDuration(data.durationSec());
                song.setFileKey(fileKey);
                song.setCoverKey(coverKey);
                song.setAlbum(album);
                int id = songs.saveAndFlush(song).getId();
                songArtists.insert(id, artistId, SongArtist.MAIN);                     // Rule 9
                featuredIds.forEach(f -> songArtists.insert(id, f, SongArtist.FEATURED));
                genreIds.forEach(g -> songGenres.insert(id, g));
                return id;
            });
            return browse.song(Objects.requireNonNull(songId));
        } catch (RuntimeException e) {
            stored.forEach(media::discard);
            throw e;
        }
    }

    @Transactional
    public SongDetail updateSong(int artistId, int songId, UpdateSongRequest req) {
        if (songs.findVisible(List.of(songId)).isEmpty()) {
            throw CatalogBrowseService.notFound("Song", songId);
        }
        if (!songArtists.existsBySongIdAndArtistIdAndCreditRole(songId, artistId, SongArtist.MAIN)) {
            throw new ApiException(ErrorCode.FORBIDDEN, "Only the main artist can edit this song");   // Rule 9
        }
        Set<Integer> genreIds = req.getGenreIds() == null ? null : requireGenres(req.getGenreIds());
        Set<Integer> featuredIds = req.getFeaturedArtistIds() == null
                ? null : requireFeatured(artistId, req.getFeaturedArtistIds());
        Album album = req.getAlbumId() == null ? null : requireOwnAlbum(artistId, req.getAlbumId());

        Song song = songs.findById(songId).orElseThrow();
        if (req.getTitle() != null) {
            song.setTitle(Texts.require(req.getTitle(), Texts.SONG_TITLE_MAX, "title"));
        }
        if (req.isAlbumIdSent()) {
            song.setAlbum(album);                                                      // Rule 6
        }
        songs.flush();
        if (genreIds != null) {
            songGenres.deleteBySongId(songId);
            genreIds.forEach(g -> songGenres.insert(songId, g));
        }
        if (featuredIds != null) {
            songArtists.deleteFeatured(songId);
            featuredIds.forEach(f -> songArtists.insert(songId, f, SongArtist.FEATURED));
        }
        return browse.song(songId);
    }

    // ---------------------------------------------------------------- albums

    @Transactional(readOnly = true)
    public List<AlbumSummary> myAlbums(int artistId) {
        return albums.findVisibleByArtist(artistId).stream().map(mapper::toSummary).toList();
    }

    public AlbumSummary createAlbum(int artistId, String title, MultipartFile cover) {
        String albumTitle = Texts.require(title, Texts.ALBUM_TITLE_MAX, "title");
        media.checkImage(cover, MediaUploader.MAX_COVER_BYTES, "cover");

        String coverKey = media.store("covers", cover);
        try {
            return tx.execute(status -> {
                Album album = new Album();
                album.setArtist(artists.getReferenceById(artistId));                   // Rule 7
                album.setTitle(albumTitle);
                album.setCoverKey(coverKey);
                return summary(albums.saveAndFlush(album).getId());
            });
        } catch (RuntimeException e) {
            media.discard(coverKey);
            throw e;
        }
    }

    /** title / cover null = giữ nguyên. */
    public AlbumSummary updateAlbum(int artistId, int albumId, String title, MultipartFile cover) {
        String albumTitle = title == null ? null : Texts.require(title, Texts.ALBUM_TITLE_MAX, "title");
        media.checkImage(cover, MediaUploader.MAX_COVER_BYTES, "cover");
        String oldKey = requireOwnAlbum(artistId, albumId).getCoverKey();

        String newKey = media.store("covers", cover);
        AlbumSummary updated;
        try {
            updated = tx.execute(status -> {
                Album album = albums.findById(albumId).orElseThrow();
                if (albumTitle != null) {
                    album.setTitle(albumTitle);
                }
                if (newKey != null) {
                    album.setCoverKey(newKey);
                }
                albums.flush();
                return summary(albumId);
            });
        } catch (RuntimeException e) {
            media.discard(newKey);
            throw e;
        }
        if (newKey != null) {
            media.discard(oldKey);
        }
        return updated;
    }

    // --------------------------------------------------------------- helpers

    private AlbumSummary summary(int albumId) {
        return albums.findVisible(albumId).map(mapper::toSummary)
                .orElseThrow(() -> CatalogBrowseService.notFound("Album", albumId));
    }

    /** Rule 7: chỉ dùng album của chính mình. */
    private Album requireOwnAlbum(int artistId, int albumId) {
        Album album = albums.findVisible(albumId).map(AlbumWithCount::getAlbum)
                .orElseThrow(() -> CatalogBrowseService.notFound("Album", albumId));
        if (album.getArtist().getId() != artistId) {
            throw new ApiException(ErrorCode.FORBIDDEN, "This album belongs to another artist");
        }
        return album;
    }

    private Set<Integer> requireGenres(Collection<Integer> genreIds) {
        Set<Integer> ids = distinct(genreIds);
        GenreRules.requireExisting(genres, ids);
        return ids;
    }

    /** Người upload luôn là main nên bị bỏ khỏi danh sách featured (Rule 9). */
    private Set<Integer> requireFeatured(int mainArtistId, Collection<Integer> artistIds) {
        Set<Integer> ids = distinct(artistIds);
        ids.remove(mainArtistId);
        if (!ids.isEmpty() && artists.findByIdInAndRemovedTimeIsNull(ids).size() != ids.size()) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "featuredArtistIds: unknown artist");
        }
        return ids;
    }

    static Set<Integer> distinct(Collection<Integer> ids) {
        Set<Integer> result = new LinkedHashSet<>();
        if (ids != null) {
            ids.stream().filter(Objects::nonNull).forEach(result::add);
        }
        return result;
    }
}
