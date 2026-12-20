package com.musicplatform.library.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.library.dto.FollowState;
import com.musicplatform.library.dto.FollowedArtist;
import com.musicplatform.library.entity.Follow;
import com.musicplatform.library.entity.FollowId;
import com.musicplatform.library.repository.FollowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Follow artist (US-09, Rule 18). Contract: docs/api/library.md. */
@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepository follows;
    private final CatalogQueryApi catalog;

    /** US-09-AC5: mới follow trước; artist bị gỡ không hiện. */
    @Transactional(readOnly = true)
    public List<FollowedArtist> following(int userId) {
        List<Follow> rows = follows.findByUserIdOrderByFollowedTimeDescArtistIdDesc(userId);
        Map<Integer, ArtistSummary> artists = catalog.findArtists(rows.stream().map(Follow::getArtistId).toList());
        return rows.stream()
                .filter(f -> artists.containsKey(f.getArtistId()))
                .map(f -> new FollowedArtist(artists.get(f.getArtistId()), f.getFollowedTime()))
                .toList();
    }

    /** US-09-AC4: khách → following = false. Artist không tồn tại hoặc đã gỡ → 404. */
    @Transactional(readOnly = true)
    public FollowState state(Integer userId, int artistId) {
        requireArtist(artistId);
        return stateOf(userId, artistId);
    }

    /** US-09-AC1, AC2, AC6: idempotent, trả số follower mới. */
    @Transactional
    public FollowState follow(int userId, int artistId) {
        requireArtist(artistId);
        if (!follows.existsById(new FollowId(userId, artistId))) {
            Follow f = new Follow();
            f.setUserId(userId);
            f.setArtistId(artistId);
            f.setFollowedTime(LocalDateTime.now());
            follows.saveAndFlush(f);
        }
        return stateOf(userId, artistId);
    }

    /** US-09-AC3, Rule 18: xoá dòng follow; idempotent. */
    @Transactional
    public FollowState unfollow(int userId, int artistId) {
        follows.deleteById(new FollowId(userId, artistId));
        follows.flush();
        return stateOf(userId, artistId);
    }

    private FollowState stateOf(Integer userId, int artistId) {
        boolean following = userId != null && follows.existsById(new FollowId(userId, artistId));
        return new FollowState(following, follows.countByArtistId(artistId));
    }

    private void requireArtist(int artistId) {
        if (catalog.findArtists(Set.of(artistId)).isEmpty()) {
            throw new ApiException(ErrorCode.NOT_FOUND, "Artist not found");
        }
    }
}
