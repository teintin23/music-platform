package com.musicplatform.search.controller;

import com.musicplatform.search.dto.SearchResponse;
import com.musicplatform.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Contract: docs/api/search.md. */
@RestController
@RequiredArgsConstructor
class SearchController {

    private final SearchService searchService;

    @GetMapping("/api/search")
    SearchResponse search(@RequestParam String q, @RequestParam(required = false) Integer limit) {
        return searchService.search(q, limit);
    }
}
