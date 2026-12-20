package com.musicplatform.catalog.service;

import com.musicplatform.catalog.repository.GenreRepository;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;

import java.util.Set;

/** Rule 5, dùng chung cho studio và admin. */
final class GenreRules {

    private GenreRules() {
    }

    static void requireExisting(GenreRepository genres, Set<Integer> genreIds) {
        if (genreIds.isEmpty()) {
            throw new ApiException(ErrorCode.GENRE_REQUIRED);
        }
        if (genres.countByIdIn(genreIds) != genreIds.size()) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "genreIds: unknown genre");
        }
    }
}
