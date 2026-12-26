package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.repository.ArtistStatsRepository;
import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistStatsService {

    private final ArtistStatsRepository statsRepo;
    private final CatalogQueryApi catalog;
    private final UserQueryApi userQueryApi;
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    public ArtistOverview getOverview(int artistId, String period) {
        validatePeriod(period);
        LocalDateTime[] range = periodRange(period);
        long totalStreams = statsRepo.countTotalStreams(artistId, range[0], range[1]);
        long monthlyListeners = statsRepo.countMonthlyListeners(artistId);
        long followerCount = statsRepo.countFollowers(artistId);
        long newFollowers7d = statsRepo.countNewFollowers(artistId, 7);
        long newFollowers30d = statsRepo.countNewFollowers(artistId, 30);

        List<Map<String, Object>> artistCharts = statsRepo.getArtistChartPositions(artistId);
        List<Map<String, Object>> songCharts = statsRepo.getSongChartPositions(artistId);
        
        List<Integer> songIds = songCharts.stream()
            .map(row -> ((Number) row.get("song_id")).intValue())
            .distinct()
            .toList();
        
        Map<Integer, SongSummary> songs = catalog.findSongs(songIds);

        List<ChartPositionDto> positions = new ArrayList<>();
        for (Map<String, Object> row : artistCharts) {
            positions.add(new ChartPositionDto(
                "artist",
                (String) row.get("period"),
                ((Number) row.get("rank")).intValue(),
                null
            ));
        }
        for (Map<String, Object> row : songCharts) {
            int songId = ((Number) row.get("song_id")).intValue();
            positions.add(new ChartPositionDto(
                "song",
                (String) row.get("period"),
                ((Number) row.get("rank")).intValue(),
                songs.get(songId)
            ));
        }

        return new ArtistOverview(
            period,
            totalStreams,
            monthlyListeners,
            followerCount,
            newFollowers7d,
            newFollowers30d,
            positions
        );
    }

    public List<ArtistSongStat> getSongStats(int artistId, String period) {
        validatePeriod(period);
        LocalDateTime[] range = periodRange(period);
        LocalDateTime[] prevRange = previousPeriodRange(period, range[0], range[1]);
        
        List<Map<String, Object>> rows = statsRepo.getArtistSongStats(
            artistId, range[0], range[1], prevRange[0], prevRange[1]
        );
        
        List<Integer> songIds = rows.stream()
            .map(row -> ((Number) row.get("song_id")).intValue())
            .toList();
            
        Map<Integer, SongSummary> songs = catalog.findSongs(songIds);
        List<ArtistSongStat> result = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            int songId = ((Number) row.get("song_id")).intValue();
            SongSummary song = songs.get(songId);
            if (song != null) {
                Object prevRankObj = row.get("prev_rank");
                Integer prevRank = prevRankObj != null ? ((Number) prevRankObj).intValue() : null;
                
                result.add(new ArtistSongStat(
                    song,
                    ((Number) row.get("streams")).longValue(),
                    ((Number) row.get("prev_streams")).longValue(),
                    ((Number) row.get("rank")).intValue(),
                    prevRank
                ));
            }
        }
        return result;
    }

    public List<HourBucket> getStreamsByHour(int artistId, String period) {
        validatePeriod(period);
        LocalDateTime[] range = periodRange(period);
        
        List<Map<String, Object>> rows = statsRepo.getStreamsByHour(artistId, range[0], range[1]);
        List<HourBucket> result = new ArrayList<>();
        
        for (Map<String, Object> row : rows) {
            result.add(new HourBucket(
                ((Number) row.get("hour")).intValue(),
                ((Number) row.get("streams")).longValue()
            ));
        }
        return result;
    }

    public PageResponse<FollowerItem> getFollowers(int artistId, int page, int size) {
        long total = statsRepo.countTotalFollowersForPage(artistId);
        List<Map<String, Object>> rows = statsRepo.getFollowers(artistId, page, size);
        
        if (rows.isEmpty()) {
            return PageResponse.empty(page, size);
        }

        List<Integer> userIds = rows.stream()
            .map(row -> ((Number) row.get("user_id")).intValue())
            .toList();

        Map<Integer, UserSummary> users = userQueryApi.findByIds(userIds);
        List<FollowerItem> items = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            int userId = ((Number) row.get("user_id")).intValue();
            UserSummary user = users.get(userId);
            if (user != null) {
                items.add(new FollowerItem(user, row.get("followed_time").toString()));
            }
        }

        return PageResponse.of(items, page, size, total);
    }

    private void validatePeriod(String period) {
        if (!Set.of("last_7_days", "last_30_days", "current_month", "all_time").contains(period)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid period: " + period);
        }
    }

    private LocalDateTime[] periodRange(String period) {
        LocalDateTime now = LocalDateTime.now(ZONE);
        return switch (period) {
            case "last_7_days" -> new LocalDateTime[]{ now.minusDays(7), now };
            case "last_30_days" -> new LocalDateTime[]{ now.minusDays(30), now };
            case "current_month" -> new LocalDateTime[]{
                now.toLocalDate().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay(),
                now
            };
            case "all_time" -> new LocalDateTime[]{ LocalDateTime.of(2000, 1, 1, 0, 0), now };
            default -> throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid period: " + period);
        };
    }

    private LocalDateTime[] previousPeriodRange(String period, LocalDateTime currentFrom, LocalDateTime currentTo) {
        long days = ChronoUnit.DAYS.between(currentFrom, currentTo);
        return switch (period) {
            case "last_7_days", "last_30_days" -> new LocalDateTime[]{ currentFrom.minusDays(days), currentFrom };
            case "current_month" -> new LocalDateTime[]{ 
                // FIX: Thêm .toLocalDate() trước khi gọi .atStartOfDay()
                currentFrom.minusMonths(1).toLocalDate().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay(),
                currentFrom.toLocalDate().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay()
            };
            case "all_time" -> new LocalDateTime[]{ currentFrom, currentTo };
            default -> throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid period: " + period);
        };
    }
}
