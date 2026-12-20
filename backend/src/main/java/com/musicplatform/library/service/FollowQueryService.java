package com.musicplatform.library.service;

import com.musicplatform.library.api.FollowQueryApi;
import com.musicplatform.library.entity.FollowId;
import com.musicplatform.library.repository.FollowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implement library.api cho trang artist của catalog (Linh). */
@Service
@RequiredArgsConstructor
class FollowQueryService implements FollowQueryApi {

    private final FollowRepository follows;

    @Override
    @Transactional(readOnly = true)
    public long countFollowers(int artistId) {
        return follows.countByArtistId(artistId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFollowing(int userId, int artistId) {
        return follows.existsById(new FollowId(userId, artistId));
    }
}
