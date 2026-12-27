package com.musicplatform.stats.controller;

import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.security.CurrentUserProvider;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.service.ArtistStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/stats/artist")
@RequiredArgsConstructor
public class ArtistStatsController {
    private final ArtistStatsService statsService;
    private final CurrentUserProvider currentUser;

    @GetMapping("/overview")
    public ArtistOverview overview(@RequestParam(defaultValue = "last_7_days") String period) {
        return statsService.getOverview(currentUser.requireArtist(), period);
    }

    @GetMapping("/songs")
    public List<ArtistSongStat> songs(@RequestParam(defaultValue = "last_7_days") String period) {
        return statsService.getSongStats(currentUser.requireArtist(), period);
    }

    @GetMapping("/streams-by-hour")
    public List<HourBucket> streamsByHour(@RequestParam(defaultValue = "last_7_days") String period) {
        return statsService.getStreamsByHour(currentUser.requireArtist(), period);
    }

    @GetMapping("/followers")
    public PageResponse<FollowerItem> followers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return statsService.getFollowers(currentUser.requireArtist(), page, size);
    }
}
