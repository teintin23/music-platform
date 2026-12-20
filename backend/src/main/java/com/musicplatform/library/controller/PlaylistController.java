package com.musicplatform.library.controller;

import com.musicplatform.library.dto.AddSongRequest;
import com.musicplatform.library.dto.CreatePlaylistRequest;
import com.musicplatform.library.dto.PlaylistDetail;
import com.musicplatform.library.dto.PlaylistSongItem;
import com.musicplatform.library.dto.PlaylistSummary;
import com.musicplatform.library.dto.ReorderRequest;
import com.musicplatform.library.dto.UpdatePlaylistRequest;
import com.musicplatform.library.service.PlaylistService;
import com.musicplatform.security.CurrentUserProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-07 · Rules 15, 16. Contract: docs/api/library.md. */
@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
class PlaylistController {

    private final PlaylistService playlists;
    private final CurrentUserProvider currentUser;

    @GetMapping("/playlists")
    List<PlaylistSummary> mine() {
        return playlists.mine(currentUser.require().id());
    }

    @PostMapping("/playlists")
    @ResponseStatus(HttpStatus.CREATED)
    PlaylistSummary create(@Valid @RequestBody CreatePlaylistRequest req) {
        return playlists.create(currentUser.require().id(), req);
    }

    /** Public GET (SecurityConfig): playlist private của người khác → 404. */
    @GetMapping("/playlists/{id}")
    PlaylistDetail detail(@PathVariable int id) {
        return playlists.detail(currentUser.find(), id);
    }

    @PatchMapping("/playlists/{id}")
    PlaylistSummary update(@PathVariable int id, @Valid @RequestBody UpdatePlaylistRequest req) {
        return playlists.update(currentUser.require().id(), id, req);
    }

    @DeleteMapping("/playlists/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable int id) {
        playlists.delete(currentUser.require().id(), id);
    }

    @PostMapping("/playlists/{id}/songs")
    @ResponseStatus(HttpStatus.CREATED)
    PlaylistSongItem addSong(@PathVariable int id, @Valid @RequestBody AddSongRequest req) {
        return playlists.addSong(currentUser.require().id(), id, req.songId());
    }

    @DeleteMapping("/playlists/{id}/songs/{songId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeSong(@PathVariable int id, @PathVariable int songId) {
        playlists.removeSong(currentUser.require().id(), id, songId);
    }

    @PutMapping("/playlists/{id}/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reorder(@PathVariable int id, @Valid @RequestBody ReorderRequest req) {
        playlists.reorder(currentUser.require().id(), id, req.songIds());
    }

    /** Public GET: playlist public của một user (US-07-AC8). */
    @GetMapping("/users/{userId}/playlists")
    List<PlaylistSummary> publicOf(@PathVariable int userId) {
        return playlists.publicOf(userId);
    }
}
