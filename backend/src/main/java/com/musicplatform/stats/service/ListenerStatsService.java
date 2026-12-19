package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.chart.repository.ChartRepository;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.repository.ListenerStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * Listener stats service.
 * Rules: 13 (stream >= 15s), 26 (only own data).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListenerStatsService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ListenerStatsRepository statsRepo;
    private final CatalogQueryApi catalog;
    private final ChartRepository chartRepository;
    private final JdbcTemplate jdbc; // Inject JdbcTemplate để query genre trực tiếp

    /**
     * GET /api/stats/me/history
     * Rule 13: History gồm TẤT CẢ plays (không lọc second_listened).
     */
    public PageResponse<PlayHistoryItem> getHistory(int userId, String fromStr, String toStr,
                                                     int page, int size) {
        LocalDateTime from = parseFrom(fromStr, LocalDateTime.MIN);
        LocalDateTime to = parseTo(toStr, LocalDateTime.now(ZONE));

        long total = statsRepo.countHistory(userId, from, to);
        List<Map<String, Object>> rows = statsRepo.findHistory(userId, from, to, page, size);

        if (rows.isEmpty()) {
            return PageResponse.empty(page, size);
        }

        List<Integer> songIds = rows.stream()
            .map(r -> ((Number) r.get("song_id")).intValue())
            .distinct()
            .toList();

        Map<Integer, SongSummary> songs = catalog.findSongs(songIds);

        List<PlayHistoryItem> items = rows.stream()
            .filter(r -> songs.containsKey(((Number) r.get("song_id")).intValue()))
            .map(r -> {
                int songId = ((Number) r.get("song_id")).intValue();
                int secondListened = ((Number) r.get("second_listened")).intValue();
                LocalDateTime startedTime = toLocalDateTime(r.get("started_time"));
                return new PlayHistoryItem(
                    ((Number) r.get("play_id")).longValue(),
                    startedTime.format(ISO),
                    secondListened,
                    secondListened >= 15,
                    songs.get(songId)
                );
            })
            .toList();

        return PageResponse.of(items, page, size, total);
    }

    /**
     * GET /api/stats/me/summary
     * Rule 13: Chỉ tính stream (>= 15s).
     * Rule 26: Chỉ dữ liệu của mình.
     */
    public ListenerSummary getSummary(int userId, String period) {
        validatePeriod(period);

        LocalDateTime[] range = periodRange(period);
        LocalDateTime from = range[0];
        LocalDateTime to = range[1];

        Map<String, Object> totals = statsRepo.countStreamsAndListeningTime(userId, from, to);
        long totalStreams = ((Number) totals.get("total_streams")).longValue();
        long totalListeningSec = ((Number) totals.get("total_listening_sec")).longValue();

        List<RankedSong> topSongs = buildTopSongs(userId, from, to);
        List<RankedArtist> topArtists = buildTopArtists(userId, from, to);
        List<RankedGenre> topGenres = buildTopGenres(userId, from, to);

        Integer chartRank = findChartRank(userId, period, to);

        return new ListenerSummary(
            period,
            totalStreams,
            totalListeningSec,
            topSongs,
            topArtists,
            topGenres,
            chartRank
        );
    }

    /**
     * GET /api/stats/me/listening-time
     */
    public List<TimeBucket> getListeningTime(int userId, String granularity,
                                              String fromStr, String toStr) {
        validateGranularity(granularity);

        LocalDateTime from = parseFrom(fromStr, LocalDateTime.now(ZONE).minusDays(30));
        LocalDateTime to = parseTo(toStr, LocalDateTime.now(ZONE));

        List<Map<String, Object>> rows = statsRepo.findListeningTimeBuckets(userId, granularity, from, to);

        return rows.stream()
            .map(r -> new TimeBucket(
                (String) r.get("bucket"),
                ((Number) r.get("seconds")).longValue()
            ))
            .toList();
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private List<RankedSong> buildTopSongs(int userId, LocalDateTime from, LocalDateTime to) {
        List<Map<String, Object>> rows = statsRepo.findTopSongs(userId, from, to, 5);
        if (rows.isEmpty()) return List.of();

        List<Integer> songIds = rows.stream()
            .map(r -> ((Number) r.get("song_id")).intValue())
            .toList();

        Map<Integer, SongSummary> songs = catalog.findSongs(songIds);

        return rows.stream()
            .filter(r -> songs.containsKey(((Number) r.get("song_id")).intValue()))
            .map(r -> new RankedSong(
                songs.get(((Number) r.get("song_id")).intValue()),
                ((Number) r.get("streams")).longValue()
            ))
            .toList();
    }

    private List<RankedArtist> buildTopArtists(int userId, LocalDateTime from, LocalDateTime to) {
        List<Map<String, Object>> rows = statsRepo.findTopArtists(userId, from, to, 5);
        if (rows.isEmpty()) return List.of();

        List<Integer> artistIds = rows.stream()
            .map(r -> ((Number) r.get("artist_id")).intValue())
            .toList();

        Map<Integer, ArtistSummary> artists = catalog.findArtists(artistIds);

        return rows.stream()
            .filter(r -> artists.containsKey(((Number) r.get("artist_id")).intValue()))
            .map(r -> new RankedArtist(
                artists.get(((Number) r.get("artist_id")).intValue()),
                ((Number) r.get("streams")).longValue()
            ))
            .toList();
    }

    private List<RankedGenre> buildTopGenres(int userId, LocalDateTime from, LocalDateTime to) {
        List<Map<String, Object>> rows = statsRepo.findTopGenres(userId, from, to, 5);
        if (rows.isEmpty()) return List.of();

        List<Integer> genreIds = rows.stream()
            .map(r -> ((Number) r.get("genre_id")).intValue())
            .toList();

        Map<Integer, GenreDto> genres = findGenresByIds(genreIds);

        return rows.stream()
            .filter(r -> genres.containsKey(((Number) r.get("genre_id")).intValue()))
            .map(r -> new RankedGenre(
                genres.get(((Number) r.get("genre_id")).intValue()),
                ((Number) r.get("streams")).longValue()
            ))
            .toList();
    }

    private Map<Integer, GenreDto> findGenresByIds(List<Integer> genreIds) {
        if (genreIds.isEmpty()) return Map.of();
        String placeholders = String.join(",", Collections.nCopies(genreIds.size(), "?"));
        String sql = "SELECT genre_id, genre_name FROM genre WHERE genre_id IN (" + placeholders + ")";
        List<Map<String, Object>> rows = jdbc.queryForList(sql, genreIds.toArray());
        
        Map<Integer, GenreDto> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            int id = ((Number) row.get("genre_id")).intValue();
            String name = (String) row.get("genre_name");
            result.put(id, new GenreDto(id, name));
        }
        return result;
    }

    private Integer findChartRank(int userId, String period, LocalDateTime to) {
        LocalDateTime generatedTime = to.toLocalDate().atStartOfDay();
        return statsRepo.findListenerChartRank(userId, period, generatedTime);
    }

    private void validatePeriod(String period) {
        if (!Set.of("last_7_days", "last_30_days", "current_month", "all_time").contains(period)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid period: " + period);
        }
    }

    private void validateGranularity(String granularity) {
        if (!Set.of("day", "week", "month").contains(granularity)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid granularity: " + granularity);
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
            case "all_time" -> new LocalDateTime[]{ LocalDateTime.of(1970, 1, 1, 0, 0), now };
            default -> throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid period: " + period);
        };
    }

    private LocalDateTime parseFrom(String fromStr, LocalDateTime defaultVal) {
        if (fromStr == null || fromStr.isBlank()) return defaultVal;
        return LocalDateTime.parse(fromStr, ISO);
    }

    private LocalDateTime parseTo(String toStr, LocalDateTime defaultVal) {
        if (toStr == null || toStr.isBlank()) return defaultVal;
        return LocalDateTime.parse(toStr, ISO);
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime ldt) return ldt;
        if (value instanceof java.sql.Timestamp ts) return ts.toLocalDateTime();
        if (value instanceof java.time.OffsetDateTime odt) return odt.toLocalDateTime();
        return LocalDateTime.parse(value.toString(), ISO);
    }
}
