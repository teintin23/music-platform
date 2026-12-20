package com.musicplatform.search.service;

import com.musicplatform.catalog.api.CatalogSearchApi;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.search.dto.SearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchService {

    static final int MAX_QUERY_LENGTH = 100;
    static final int DEFAULT_LIMIT = 10;
    static final int MAX_LIMIT = 50;

    private final CatalogSearchApi catalog;

    /** limit áp cho từng nhóm; ngoài 1..50 thì tự kẹp lại như phân trang (docs/api/search.md). */
    public SearchResponse search(String q, Integer limit) {
        String keyword = q.trim();
        if (keyword.isEmpty() || keyword.length() > MAX_QUERY_LENGTH) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "q: length must be between 1 and " + MAX_QUERY_LENGTH);
        }
        int max = limit == null || limit < 1 ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);
        return new SearchResponse(catalog.searchSongs(keyword, max), catalog.searchArtists(keyword, max),
                catalog.searchAlbums(keyword, max));
    }
}
