package com.musicplatform.stats.controller;

import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.security.CurrentUserProvider;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.service.AdminStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final AdminStatsService statsService;
    private final CurrentUserProvider currentUser;

    @GetMapping("/overview")
    public AdminOverview overview() {
        currentUser.requireAdmin();
        return statsService.getOverview();
    }

    @GetMapping("/streams-per-day")
    public List<StreamsPerDay> streamsPerDay(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        currentUser.requireAdmin();
        return statsService.getStreamsPerDay(from, to);
    }

    @GetMapping("/top-songs")
    public List<TopSongAdmin> topSongs(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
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

    @GetMapping("/artists/followers")
    public PageResponse<ArtistFollowerStat> artistFollowers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        currentUser.requireAdmin();
        return statsService.getArtistFollowers(page, size);
    }

    @GetMapping("/artists/{artistId}/followers")
    public PageResponse<FollowerItem> artistFollowerDetail(
        @PathVariable int artistId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        currentUser.requireAdmin();
        return statsService.getArtistFollowerDetail(artistId, page, size);
    }
}
