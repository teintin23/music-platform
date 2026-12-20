package com.musicplatform.admin.controller;

import com.musicplatform.admin.dto.UpdateAlbumAdminRequest;
import com.musicplatform.admin.dto.UpdateArtistAdminRequest;
import com.musicplatform.admin.dto.UpdateSongAdminRequest;
import com.musicplatform.catalog.api.CatalogModerationApi;
import com.musicplatform.catalog.api.dto.AdminAlbumRow;
import com.musicplatform.catalog.api.dto.AdminArtistRow;
import com.musicplatform.catalog.api.dto.AdminSongRow;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kiểm duyệt catalogue (US-12, Rules 5, 28). Chỉ admin: SecurityConfig chặn /api/admin/** và
 * mỗi handler gọi requireAdmin(). Ghi dữ liệu do catalog (Linh) làm qua CatalogModerationApi;
 * lỗi nghiệp vụ của catalog (404, 400 GENRE_REQUIRED, 409) được trả nguyên.
 * Contract: docs/api/admin.md.
 */
@RestController
@RequestMapping("/api/admin/catalog")
class AdminCatalogController {

    private final CatalogModerationApi moderation;
    private final CurrentUserProvider currentUser;

    AdminCatalogController(CatalogModerationApi moderation, CurrentUserProvider currentUser) {
        this.moderation = moderation;
        this.currentUser = currentUser;
    }

    // ---- songs -------------------------------------------------------------

    @GetMapping("/songs")
    PageResponse<AdminSongRow> songs(@RequestParam(required = false) String q,
                                     @RequestParam(required = false) Boolean removed,
                                     @RequestParam(required = false) Integer page,
                                     @RequestParam(required = false) Integer size) {
        currentUser.requireAdmin();
        return moderation.listSongs(q, removed, PageResponse.clampPage(page), PageResponse.clampSize(size));
    }

    @PatchMapping("/songs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateSong(@PathVariable int id, @Valid @RequestBody UpdateSongAdminRequest req) {
        currentUser.requireAdmin();
        moderation.updateSong(id, req.title(), req.genreIds());
    }

    @PostMapping("/songs/{id}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeSong(@PathVariable int id) {
        moderation.removeSong(id, adminId());
    }

    @PostMapping("/songs/{id}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void restoreSong(@PathVariable int id) {
        currentUser.requireAdmin();
        moderation.restoreSong(id);
    }

    // ---- albums ------------------------------------------------------------

    @GetMapping("/albums")
    PageResponse<AdminAlbumRow> albums(@RequestParam(required = false) String q,
                                       @RequestParam(required = false) Boolean removed,
                                       @RequestParam(required = false) Integer page,
                                       @RequestParam(required = false) Integer size) {
        currentUser.requireAdmin();
        return moderation.listAlbums(q, removed, PageResponse.clampPage(page), PageResponse.clampSize(size));
    }

    @PatchMapping("/albums/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateAlbum(@PathVariable int id, @Valid @RequestBody UpdateAlbumAdminRequest req) {
        currentUser.requireAdmin();
        moderation.updateAlbum(id, req.title());
    }

    @PostMapping("/albums/{id}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeAlbum(@PathVariable int id) {
        moderation.removeAlbum(id, adminId());
    }

    @PostMapping("/albums/{id}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void restoreAlbum(@PathVariable int id) {
        currentUser.requireAdmin();
        moderation.restoreAlbum(id);
    }

    // ---- artists -----------------------------------------------------------

    @GetMapping("/artists")
    PageResponse<AdminArtistRow> artists(@RequestParam(required = false) String q,
                                         @RequestParam(required = false) Boolean removed,
                                         @RequestParam(required = false) Integer page,
                                         @RequestParam(required = false) Integer size) {
        currentUser.requireAdmin();
        return moderation.listArtists(q, removed, PageResponse.clampPage(page), PageResponse.clampSize(size));
    }

    @PatchMapping("/artists/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateArtist(@PathVariable int id, @Valid @RequestBody UpdateArtistAdminRequest req) {
        currentUser.requireAdmin();
        moderation.updateArtist(id, req.artistName());
    }

    @PostMapping("/artists/{id}/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeArtist(@PathVariable int id) {
        moderation.removeArtist(id, adminId());
    }

    @PostMapping("/artists/{id}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void restoreArtist(@PathVariable int id) {
        currentUser.requireAdmin();
        moderation.restoreArtist(id);
    }

    /** Rule 28: removed_by = admin đang đăng nhập. */
    private int adminId() {
        currentUser.requireAdmin();
        return currentUser.require().id();
    }
}
