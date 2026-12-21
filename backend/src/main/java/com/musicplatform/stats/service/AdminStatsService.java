package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.common.dto.PageResponse;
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
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStatsService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final AdminStatsRepository statsRepo;
    private final CatalogQueryApi catalog;
    private final UserQueryApi userQueryApi;

    // 1. GET /overview (không tham số, trả về số liệu hôm nay)
    public AdminOverview getOverview() {
        LocalDate today = LocalDate.now(ZONE);
        LocalDateTime from = today.atStartOfDay();
        LocalDateTime to = from.plusDays(1);
        
        long totalUsers = statsRepo.countTotalUsers();
        long totalSongs = statsRepo.countTotalSongs();
        long totalArtists = statsRepo.countTotalArtists();
        Map<String, Object> playStats = statsRepo.countPlaysAndStreams(from, to);
        long streamsToday = ((Number) playStats.get("total_streams")).longValue();

        return new AdminOverview(totalSongs, totalUsers, totalArtists, streamsToday);
    }

    // 2. GET /streams-per-day?from&to (LocalDate)
    public List<StreamsPerDay> getStreamsPerDay(LocalDate from, LocalDate to) {
        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.plusDays(1).atStartOfDay();
        
        List<Map<String, Object>> rows = statsRepo.getStreamsPerDay(fromDateTime, toDateTime);
        
        Map<String, Long> streamsByDate = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            streamsByDate.put((String) row.get("date"), ((Number) row.get("streams")).longValue());
        }
        
        List<LocalDate> dateRange = statsRepo.generateDateRange(from, to);
        return dateRange.stream()
            .map(date -> {
                String dateStr = date.format(DATE_FMT);
                return new StreamsPerDay(dateStr, streamsByDate.getOrDefault(dateStr, 0L));
            })
            .toList();
    }

    // 3. GET /top-songs?from&to&limit (Sửa thành nhận LocalDate)
    public List<TopSongAdmin> getTopSongs(LocalDate from, LocalDate to, int limit) {
        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.plusDays(1).atStartOfDay();
        
        List<Map<String, Object>> rows = statsRepo.getTopSongs(fromDateTime, toDateTime, limit);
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

    // 4. GET /recent-plays?limit
    public List<RecentPlay> getRecentPlays(int limit) {
        List<Map<String, Object>> rows = statsRepo.getRecentPlays(limit);
        if (rows.isEmpty()) {
            return List.of();
        }
        
        List<Integer> songIds = rows.stream().map(row -> ((Number) row.get("song_id")).intValue()).distinct().toList();
        List<Integer> userIds = rows.stream().map(row -> ((Number) row.get("user_id")).intValue()).distinct().toList();
        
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

    // 5. GET /artists/followers?page&size
    public PageResponse<ArtistFollowerStat> getArtistFollowers(int page, int size) {
        long total = statsRepo.countTotalArtists();
        List<Map<String, Object>> rows = statsRepo.getArtistFollowerStats(page, size);
        
        if (rows.isEmpty()) {
            return PageResponse.empty(page, size);
        }

        List<Integer> artistIds = rows.stream()
            .map(row -> ((Number) row.get("artist_id")).intValue())
            .toList();
        
        Map<Integer, ArtistSummary> artists = catalog.findArtists(artistIds);

        List<ArtistFollowerStat> items = rows.stream()
            .map(row -> {
                int artistId = ((Number) row.get("artist_id")).intValue();
                ArtistSummary artist = artists.get(artistId);
                // Fallback nếu artist bị xóa nhưng vẫn còn trong query (hiếm khi xảy ra nhờ WHERE removed_time IS NULL)
                if (artist == null) {
                    artist = new ArtistSummary(artistId, "Unknown", null);
                }
                return new ArtistFollowerStat(
                    artist,
                    ((Number) row.get("follower_count")).longValue(),
                    ((Number) row.get("new_followers_7d")).longValue(),
                    ((Number) row.get("new_followers_30d")).longValue()
                );
                })
            .toList();
        
        return PageResponse.of(items, page, size, total);
    }

    // 6. GET /artists/{artistId}/followers?page&size
    public PageResponse<FollowerItem> getArtistFollowerDetail(int artistId, int page, int size) {
        long total = statsRepo.countFollowersForArtist(artistId);
        List<Map<String, Object>> rows = statsRepo.getFollowersForArtist(artistId, page, size);
        
        if (rows.isEmpty()) return PageResponse.empty(page, size);
        
        List<Integer> userIds = rows.stream()
            .map(row -> ((Number) row.get("user_id")).intValue())
            .toList();
        
        Map<Integer, UserSummary> users = userQueryApi.findByIds(userIds);
        
        List<FollowerItem> items = rows.stream()
            .filter(row -> users.containsKey(((Number) row.get("user_id")).intValue()))
            .map(row -> new FollowerItem(
                users.get(((Number) row.get("user_id")).intValue()),
                row.get("followed_time").toString()
            ))
            .toList();
        
        return PageResponse.of(items, page, size, total);
    }
}