package com.musicplatform.library.controller;

import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.library.dto.LikedSongItem;
import com.musicplatform.library.service.LikeService;
import com.musicplatform.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-08 · Rule 17. Contract: docs/api/library.md. */
@RestController
@RequestMapping("/api/library/liked")
@RequiredArgsConstructor
class LikeController {

    private final LikeService likes;
    private final CurrentUserProvider currentUser;

    @GetMapping
    PageResponse<LikedSongItem> list(@RequestParam(required = false) Integer page,
                                     @RequestParam(required = false) Integer size) {
        return likes.list(currentUser.require().id(), PageResponse.clampPage(page), PageResponse.clampSize(size));
    }

    @GetMapping("/ids")
    List<Integer> ids(@RequestParam(required = false) List<Integer> songIds) {
        return likes.likedAmong(currentUser.require().id(), songIds == null ? List.of() : songIds);
    }

    @PutMapping("/{songId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void like(@PathVariable int songId) {
        likes.like(currentUser.require().id(), songId);
    }

    @DeleteMapping("/{songId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unlike(@PathVariable int songId) {
        likes.unlike(currentUser.require().id(), songId);
    }
}
