package com.musicplatform.library.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.library.dto.LikedSongItem;
import com.musicplatform.library.entity.LikedSong;
import com.musicplatform.library.entity.LikedSongId;
import com.musicplatform.library.repository.LikedSongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Liked songs (US-08, Rule 17: tách biệt playlist, không đụng bảng playlist). Contract: docs/api/library.md. */
@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikedSongRepository likes;
    private final CatalogQueryApi catalog;

    /**
     * Mới like trước. Lọc bài bị gỡ (Rule 28) trước khi phân trang để mỗi trang đủ size
     * và totalItems đúng; danh sách like của 1 người nhỏ nên lọc trong bộ nhớ.
     */
    @Transactional(readOnly = true)
    public PageResponse<LikedSongItem> list(int userId, int page, int size) {
        List<LikedSong> rows = likes.findByUserIdOrderByLikedTimeDescSongIdDesc(userId);
        Map<Integer, SongSummary> songs = catalog.findSongs(rows.stream().map(LikedSong::getSongId).toList());
        List<LikedSongItem> visible = rows.stream()
                .filter(r -> songs.containsKey(r.getSongId()))
                .map(r -> new LikedSongItem(r.getLikedTime(), songs.get(r.getSongId())))
                .toList();
        int from = (int) Math.min((long) page * size, visible.size());
        int to = Math.min(from + size, visible.size());
        int totalPages = (visible.size() + size - 1) / size;
        return new PageResponse<>(visible.subList(from, to), page, size, visible.size(), totalPages);
    }

    /** US-08-AC5. */
    @Transactional(readOnly = true)
    public List<Integer> likedAmong(int userId, List<Integer> songIds) {
        if (songIds.isEmpty()) return List.of();
        return likes.findLikedSongIds(userId, songIds);
    }

    /** US-08-AC1, AC2: idempotent. Bài không tồn tại hoặc đã gỡ → 404. */
    @Transactional
    public void like(int userId, int songId) {
        if (catalog.findSong(songId).isEmpty()) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Song not found");
        }
        if (likes.existsById(new LikedSongId(userId, songId))) return;
        LikedSong l = new LikedSong();
        l.setUserId(userId);
        l.setSongId(songId);
        l.setLikedTime(LocalDateTime.now());
        likes.save(l);
    }

    /** US-08-AC3: idempotent. */
    @Transactional
    public void unlike(int userId, int songId) {
        likes.deleteById(new LikedSongId(userId, songId));
    }
}
