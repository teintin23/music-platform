package com.musicplatform.stats.controller;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.security.CurrentUserProvider;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.service.AdminStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final AdminStatsService statsService;
    private final CurrentUserProvider currentUser;

    @GetMapping("/overview")
    public AdminOverview overview(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        currentUser.requireAdmin(); // Rule 20, 26
        return statsService.getOverview(from, to);
    }

    @GetMapping("/streams-per-day")
    public List<StreamsPerDay> streamsPerDay(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        currentUser.requireAdmin();
        return statsService.getStreamsPerDay(from, to);
    }

    @GetMapping("/top-songs")
    public List<TopSongAdmin> topSongs(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
        @RequestParam(defaultValue = "10") int limit
    ) {
        currentUser.requireAdmin();
        if (limit < 1 || limit > 100) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "limit must be between 1 and 100");
        }
        return statsService.getTopSongs(from, to, limit);
    }

    @GetMapping("/recent-plays")
    public List<RecentPlay> recentPlays(@RequestParam(defaultValue = "50") int limit) {
        currentUser.requireAdmin();
        if (limit < 1 || limit > 100) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "limit must be between 1 and 100");
        }
        return statsService.getRecentPlays(limit);
    }
}
