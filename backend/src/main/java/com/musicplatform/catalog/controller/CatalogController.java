package com.musicplatform.catalog.controller;

import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.dto.AlbumDetail;
import com.musicplatform.catalog.dto.ArtistDetail;
import com.musicplatform.catalog.dto.GenreWithCount;
import com.musicplatform.catalog.dto.SongDetail;
import com.musicplatform.catalog.service.CatalogBrowseService;
import com.musicplatform.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Khám phá, không cần đăng nhập. Contract: docs/api/catalog.md (Public). */
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
class CatalogController {

    private final CatalogBrowseService catalog;

    @GetMapping("/songs/newest")
    PageResponse<SongSummary> newest(@RequestParam(required = false) Integer page,
                                     @RequestParam(required = false) Integer size) {
        return catalog.newestSongs(page, size);
    }

    @GetMapping("/songs/{id}")
    SongDetail song(@PathVariable int id) {
        return catalog.song(id);
    }

    @GetMapping("/genres")
    List<GenreWithCount> genres() {
        return catalog.genres();
    }

    @GetMapping("/genres/{id}/songs")
    PageResponse<SongSummary> genreSongs(@PathVariable int id, @RequestParam(required = false) Integer page,
                                         @RequestParam(required = false) Integer size) {
        return catalog.songsByGenre(id, page, size);
    }

    @GetMapping("/artists")
    PageResponse<ArtistSummary> artists(@RequestParam(required = false) Integer page,
                                        @RequestParam(required = false) Integer size) {
        return catalog.artists(page, size);
    }

    @GetMapping("/artists/{id}")
    ArtistDetail artist(@PathVariable int id) {
        return catalog.artist(id);
    }

    @GetMapping("/albums/{id}")
    AlbumDetail album(@PathVariable int id) {
        return catalog.album(id);
    }
}
