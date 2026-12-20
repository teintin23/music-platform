package com.musicplatform.admin.controller;

import com.musicplatform.admin.dto.GenreRequest;
import com.musicplatform.catalog.api.CatalogModerationApi;
import com.musicplatform.catalog.api.dto.GenreAdminRow;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Quản lý genre (US-12, Rule 11). Chỉ admin. Trùng tên → 409 GENRE_NAME_TAKEN,
 * xoá genre còn bài dùng → 409 GENRE_IN_USE (do catalog kiểm). Contract: docs/api/admin.md.
 */
@RestController
@RequestMapping("/api/admin/genres")
class AdminGenreController {

    private final CatalogModerationApi moderation;
    private final CurrentUserProvider currentUser;

    AdminGenreController(CatalogModerationApi moderation, CurrentUserProvider currentUser) {
        this.moderation = moderation;
        this.currentUser = currentUser;
    }

    @GetMapping
    List<GenreAdminRow> list() {
        currentUser.requireAdmin();
        return moderation.listGenres();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    GenreDto create(@Valid @RequestBody GenreRequest req) {
        currentUser.requireAdmin();
        return moderation.createGenre(req.name().trim());
    }

    @PatchMapping("/{id}")
    GenreDto rename(@PathVariable int id, @Valid @RequestBody GenreRequest req) {
        currentUser.requireAdmin();
        return moderation.renameGenre(id, req.name().trim());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable int id) {
        currentUser.requireAdmin();
        moderation.deleteGenre(id);
    }
}
