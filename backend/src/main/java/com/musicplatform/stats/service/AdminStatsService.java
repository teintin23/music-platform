package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.repository.AdminStatsRepository;
import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStatsService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final AdminStatsRepository statsRepo;
    private final CatalogQueryApi catalog;
    private final UserQueryApi userQueryApi;

    public AdminOverview getOverview(LocalDateTime from, LocalDateTime to) {
        long totalUsers = statsRepo.countTotalUsers();
        long totalSongs = statsRepo.countTotalSongs();
        Map<String, Object> playStats = statsRepo.countPlaysAndStreams(from, to);
        long totalPlays = ((Number) playStats.get("total_plays")).longValue();
        long totalStreams = ((Number) playStats.get("total_streams")).longValue();
        long dailyActiveUsers = statsRepo.countDailyActiveUsers(from, to);

        return new AdminOverview(
            new AdminOverview.Period(from.format(ISO_FMT), to.format(ISO_FMT)),
            totalUsers,
            totalSongs,
            totalPlays,
            totalStreams,
            dailyActiveUsers
        );
    }

    /**
     * GET /api/admin/stats/streams-per-day?from&to
     * Rule: Returns EVERY day in the range, even days with 0 streams.
     */
    public List<StreamsPerDay> getStreamsPerDay(LocalDateTime from, LocalDateTime to) {
        List<Map<String, Object>> rows = statsRepo.getStreamsPerDay(from, to);
        
        // Map results by date
        Map<String, Long> streamsByDate = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String date = (String) row.get("date");
            long streams = ((Number) row.get("streams")).longValue();
            streamsByDate.put(date, streams);
        }
        
        // Generate complete date range and fill gaps with 0
        List<LocalDate> dateRange = statsRepo.generateDateRange(from.toLocalDate(), to.toLocalDate());
        
        return dateRange.stream()
            .map(date -> {
                String dateStr = date.format(DATE_FMT);
                long streams = streamsByDate.getOrDefault(dateStr, 0L);
                return new StreamsPerDay(dateStr, streams);
            })
            .toList();
    }

    public List<TopSongAdmin> getTopSongs(LocalDateTime from, LocalDateTime to, int limit) {
        List<Map<String, Object>> rows = statsRepo.getTopSongs(from, to, limit);
        
        if (rows.isEmpty()) {
            return List.of();
        }
        
        List<Integer> songIds = rows.stream()
            .map(row -> ((Number) row.get("song_id")).intValue())
            .toList();
        
        Map<Integer, SongSummary> songs = catalog.findSongs(songIds);
        
        return rows.stream()
            .filter(row -> songs.containsKey(((Number) row.get("song_id")).intValue()))
            .map(row -> {
                int songId = ((Number) row.get("song_id")).intValue();
                return new TopSongAdmin(
                    songs.get(songId),
                    ((Number) row.get("streams")).longValue(),
                    ((Number) row.get("listeners")).longValue(),
                    ((Number) row.get("total_listening_sec")).longValue()
                );
            })
            .toList();
    }

    public List<RecentPlay> getRecentPlays(int limit) {
        List<Map<String, Object>> rows = statsRepo.getRecentPlays(limit);
        
        if (rows.isEmpty()) {
            return List.of();
        }
        
        List<Integer> songIds = rows.stream()
            .map(row -> ((Number) row.get("song_id")).intValue())
            .distinct()
            .toList();
        
        List<Integer> userIds = rows.stream()
            .map(row -> ((Number) row.get("user_id")).intValue())
            .distinct()
            .toList();
        
        Map<Integer, SongSummary> songs = catalog.findSongs(songIds);
        Map<Integer, UserSummary> users = userQueryApi.findByIds(userIds);
        
        return rows.stream()
            .filter(row -> {
                int songId = ((Number) row.get("song_id")).intValue();
                int userId = ((Number) row.get("user_id")).intValue();
                return songs.containsKey(songId) && users.containsKey(userId);
            })
            .map(row -> {
                int songId = ((Number) row.get("song_id")).intValue();
                int userId = ((Number) row.get("user_id")).intValue();
                int secondListened = ((Number) row.get("second_listened")).intValue();
                
                return new RecentPlay(
                    ((Number) row.get("play_id")).longValue(),
                    row.get("started_time").toString(),
                    secondListened,
                    secondListened >= 15,
                    songs.get(songId),
                    users.get(userId)
                );
            })
            .toList();
    }
}
