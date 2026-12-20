package com.musicplatform.library.controller;

import com.musicplatform.library.dto.FollowState;
import com.musicplatform.library.dto.FollowedArtist;
import com.musicplatform.library.service.FollowService;
import com.musicplatform.security.CurrentUser;
import com.musicplatform.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-09 · Rule 18. Contract: docs/api/library.md. */
@RestController
@RequestMapping("/api/library/following")
@RequiredArgsConstructor
class FollowController {

    private final FollowService follows;
    private final CurrentUserProvider currentUser;

    @GetMapping
    List<FollowedArtist> following() {
        return follows.following(currentUser.require().id());
    }

    /** Public GET: khách nhận following = false (US-09-AC4). */
    @GetMapping("/{artistId}")
    FollowState state(@PathVariable int artistId) {
        return follows.state(currentUser.find().map(CurrentUser::id).orElse(null), artistId);
    }

    @PutMapping("/{artistId}")
    FollowState follow(@PathVariable int artistId) {
        return follows.follow(currentUser.require().id(), artistId);
    }

    @DeleteMapping("/{artistId}")
    FollowState unfollow(@PathVariable int artistId) {
        return follows.unfollow(currentUser.require().id(), artistId);
    }
}
