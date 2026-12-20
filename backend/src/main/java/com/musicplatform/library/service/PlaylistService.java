package com.musicplatform.library.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.library.dto.CreatePlaylistRequest;
import com.musicplatform.library.dto.PlaylistDetail;
import com.musicplatform.library.dto.PlaylistSongItem;
import com.musicplatform.library.dto.PlaylistSummary;
import com.musicplatform.library.dto.UpdatePlaylistRequest;
import com.musicplatform.library.entity.Playlist;
import com.musicplatform.library.entity.PlaylistSong;
import com.musicplatform.library.entity.PlaylistSongId;
import com.musicplatform.library.repository.PlaylistRepository;
import com.musicplatform.library.repository.PlaylistSongRepository;
import com.musicplatform.security.CurrentUser;
import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Playlist (US-07, Rules 15, 16, 28). Contract: docs/api/library.md.
 * Bài bị gỡ (Rule 28) vẫn giữ dòng playlist_song nhưng không trả về, không tính vào songCount/cover.
 */
@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlists;
    private final PlaylistSongRepository playlistSongs;
    private final CatalogQueryApi catalog;
    private final UserQueryApi users;

    // ---- đọc ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<PlaylistSummary> mine(int userId) {
        return summaries(playlists.findByUserIdOrderByCreatedTimeDescPlaylistIdDesc(userId));
    }

    /** US-07-AC8: chỉ playlist public của user đó. */
    @Transactional(readOnly = true)
    public List<PlaylistSummary> publicOf(int userId) {
        return summaries(playlists.findByUserIdAndPublicPlaylistTrueOrderByCreatedTimeDescPlaylistIdDesc(userId));
    }

    /** US-07-AC3: private của người khác (hoặc khách) → 404, không lộ là có tồn tại. */
    @Transactional(readOnly = true)
    public PlaylistDetail detail(Optional<CurrentUser> viewer, int playlistId) {
        Playlist p = playlists.findById(playlistId)
                .filter(pl -> pl.isPublicPlaylist() || viewer.map(u -> u.id() == pl.getUserId()).orElse(false))
                .orElseThrow(() -> notFound("Playlist"));
        List<PlaylistSongItem> songs = visibleItems(playlistSongs.findByPlaylistIdOrderByPositionAsc(playlistId));
        String cover = songs.isEmpty() ? null : songs.getFirst().song().coverUrl();
        return new PlaylistDetail(p.getPlaylistId(), p.getName(), p.isPublicPlaylist(), songs.size(), cover,
                p.getCreatedTime(), owner(p.getUserId()), songs);
    }

    // ---- sửa playlist ------------------------------------------------------

    /** US-07-AC1, Rule 15: chủ sở hữu là người gọi, mặc định private. */
    @Transactional
    public PlaylistSummary create(int userId, CreatePlaylistRequest req) {
        Playlist p = new Playlist();
        p.setUserId(userId);
        p.setName(cleanName(req.name()));
        p.setPublicPlaylist(Boolean.TRUE.equals(req.isPublic()));
        p.setCreatedTime(LocalDateTime.now());
        playlists.save(p);
        return new PlaylistSummary(p.getPlaylistId(), p.getName(), p.isPublicPlaylist(), 0, null,
                p.getCreatedTime(), owner(userId));
    }

    /** US-07-AC2. */
    @Transactional
    public PlaylistSummary update(int userId, int playlistId, UpdatePlaylistRequest req) {
        Playlist p = requireOwned(userId, playlistId, false);
        if (req.name() != null) p.setName(cleanName(req.name()));
        if (req.isPublic() != null) p.setPublicPlaylist(req.isPublic());
        return summaries(List.of(p)).getFirst();
    }

    /** US-07-AC9. playlist_song xoá theo ON DELETE CASCADE. */
    @Transactional
    public void delete(int userId, int playlistId) {
        playlists.delete(requireOwned(userId, playlistId, false));
    }

    // ---- bài trong playlist ------------------------------------------------

    /** US-07-AC4, Rule 16: thêm vào cuối; đã có → 409. Bài không tồn tại hoặc đã gỡ → 404. */
    @Transactional
    public PlaylistSongItem addSong(int userId, int playlistId, int songId) {
        requireOwned(userId, playlistId, true);
        SongSummary song = catalog.findSong(songId).orElseThrow(() -> notFound("Song"));
        if (playlistSongs.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new ApiException(ErrorCode.SONG_ALREADY_IN_PLAYLIST);
        }
        PlaylistSong ps = new PlaylistSong();
        ps.setPlaylistId(playlistId);
        ps.setSongId(songId);
        ps.setAddedTime(LocalDateTime.now());
        ps.setPosition(playlistSongs.maxPosition(playlistId) + 1);
        playlistSongs.save(ps);
        return new PlaylistSongItem(visiblePosition(playlistId, songId), ps.getAddedTime(), song);
    }

    /** US-07-AC5: xoá rồi dồn position về 1..n. */
    @Transactional
    public void removeSong(int userId, int playlistId, int songId) {
        requireOwned(userId, playlistId, true);
        PlaylistSong ps = playlistSongs.findById(new PlaylistSongId(playlistId, songId))
                .orElseThrow(() -> notFound("Song in playlist"));
        int position = ps.getPosition();
        playlistSongs.delete(ps);
        playlistSongs.shiftUpAfter(playlistId, position);
    }

    /**
     * US-07-AC6: songIds phải đúng tập bài đang hiện (không thiếu, thừa, trùng), nếu không 400.
     * Bài bị gỡ (người dùng không thấy) xếp xuống cuối, giữ thứ tự cũ. 1 transaction, unique position deferred.
     */
    @Transactional
    public void reorder(int userId, int playlistId, List<Integer> songIds) {
        requireOwned(userId, playlistId, true);
        List<PlaylistSong> rows = playlistSongs.findByPlaylistIdOrderByPositionAsc(playlistId);
        Set<Integer> visible = catalog.findSongs(rows.stream().map(PlaylistSong::getSongId).toList()).keySet();
        Set<Integer> requested = new HashSet<>(songIds);
        if (requested.size() != songIds.size() || !requested.equals(visible)) {
            throw new ApiException(ErrorCode.INVALID_PLAYLIST_ORDER);
        }
        Map<Integer, PlaylistSong> bySong = rows.stream()
                .collect(Collectors.toMap(PlaylistSong::getSongId, r -> r, (a, b) -> a, LinkedHashMap::new));
        List<PlaylistSong> ordered = new ArrayList<>();
        songIds.forEach(id -> ordered.add(bySong.get(id)));
        rows.stream().filter(r -> !visible.contains(r.getSongId())).forEach(ordered::add);
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setPosition(i + 1);
        }
        playlistSongs.saveAllAndFlush(ordered);
    }

    // ---- helper ------------------------------------------------------------

    /** Không tồn tại → 404; của người khác → 403 (US-07-AC2). lock = khoá dòng khi sửa danh sách bài. */
    private Playlist requireOwned(int userId, int playlistId, boolean lock) {
        Playlist p = (lock ? playlists.findForUpdate(playlistId) : playlists.findById(playlistId))
                .orElseThrow(() -> notFound("Playlist"));
        if (p.getUserId() != userId) {
            throw new ApiException(ErrorCode.FORBIDDEN, "Only the owner can change this playlist");
        }
        return p;
    }

    private List<PlaylistSummary> summaries(List<Playlist> list) {
        if (list.isEmpty()) return List.of();
        List<PlaylistSong> rows = playlistSongs.findByPlaylistIdInOrderByPlaylistIdAscPositionAsc(
                list.stream().map(Playlist::getPlaylistId).toList());
        Map<Integer, SongSummary> songs = catalog.findSongs(rows.stream().map(PlaylistSong::getSongId).toList());
        Map<Integer, List<SongSummary>> visibleByPlaylist = new LinkedHashMap<>();
        for (PlaylistSong r : rows) {
            SongSummary s = songs.get(r.getSongId());
            if (s != null) visibleByPlaylist.computeIfAbsent(r.getPlaylistId(), k -> new ArrayList<>()).add(s);
        }
        Map<Integer, UserSummary> owners = users.findByIds(list.stream().map(Playlist::getUserId).toList());
        return list.stream().map(p -> {
            List<SongSummary> visible = visibleByPlaylist.getOrDefault(p.getPlaylistId(), List.of());
            return new PlaylistSummary(p.getPlaylistId(), p.getName(), p.isPublicPlaylist(), visible.size(),
                    visible.isEmpty() ? null : visible.getFirst().coverUrl(), p.getCreatedTime(),
                    owners.getOrDefault(p.getUserId(), new UserSummary(p.getUserId(), null)));
        }).toList();
    }

    /** Position trả cho client đánh số lại 1..k trên các bài đang hiện. */
    private List<PlaylistSongItem> visibleItems(List<PlaylistSong> rows) {
        Map<Integer, SongSummary> songs = catalog.findSongs(rows.stream().map(PlaylistSong::getSongId).toList());
        List<PlaylistSongItem> items = new ArrayList<>();
        for (PlaylistSong r : rows) {
            SongSummary s = songs.get(r.getSongId());
            if (s != null) items.add(new PlaylistSongItem(items.size() + 1, r.getAddedTime(), s));
        }
        return items;
    }

    private int visiblePosition(int playlistId, int songId) {
        List<PlaylistSongItem> items = visibleItems(playlistSongs.findByPlaylistIdOrderByPositionAsc(playlistId));
        return items.stream().filter(i -> i.song().id() == songId).findFirst()
                .map(PlaylistSongItem::position).orElse(items.size());
    }

    private UserSummary owner(int userId) {
        return users.findById(userId).orElse(new UserSummary(userId, null));
    }

    private static String cleanName(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty() || n.length() > 100) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Playlist name must be 1-100 characters");
        }
        return n;
    }

    private static ApiException notFound(String what) {
        return new ApiException(ErrorCode.NOT_FOUND, what + " not found");
    }
}
