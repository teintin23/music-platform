package com.musicplatform.stats.controller;

import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.security.CurrentUserProvider;
import com.musicplatform.stats.dto.ListenerSummary;
import com.musicplatform.stats.dto.PlayHistoryItem;
import com.musicplatform.stats.dto.TimeBucket;
import com.musicplatform.stats.service.ListenerStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stats/me")
@RequiredArgsConstructor
public class ListenerStatsController {

    private final ListenerStatsService statsService;
    private final CurrentUserProvider currentUser;

    @GetMapping("/history")
    public PageResponse<PlayHistoryItem> history(
        @RequestParam(required = false) String from,
        @RequestParam(required = false) String to,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        int userId = currentUser.require().id();
        return statsService.getHistory(userId, from, to, page, size);
    }

    @GetMapping("/summary")
    public ListenerSummary summary(
        @RequestParam(defaultValue = "last_7_days") String period
    ) {
        int userId = currentUser.require().id();
        return statsService.getSummary(userId, period);
    }

    @GetMapping("/listening-time")
    public List<TimeBucket> listeningTime(
        @RequestParam(defaultValue = "day") String granularity,
        @RequestParam(required = false) String from,
        @RequestParam(required = false) String to
    ) {
        int userId = currentUser.require().id();
        return statsService.getListeningTime(userId, granularity, from, to);
    }
}
