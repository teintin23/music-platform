package com.musicplatform.chart.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.chart.dto.ChartEntry;
import com.musicplatform.chart.dto.ChartLatestResponse;
import com.musicplatform.chart.dto.ChartResponse;
import com.musicplatform.chart.entity.Chart;
import com.musicplatform.chart.repository.ChartQueryRepository;
import com.musicplatform.chart.repository.ChartRepository;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChartQueryService {

    private static final Set<String> CHART_TYPES = Set.of("song", "artist", "listener");
    private static final Set<String> CHART_PERIODS = Set.of("last_7_days", "current_month", "all_time");

    private final ChartRepository chartRepository;
    private final ChartQueryRepository chartQueryRepository;
    private final CatalogQueryApi catalogQueryApi;
    private final UserQueryApi userQueryApi;

    public ChartResponse getChart(String type, String period) {
        validateType(type);
        validatePeriod(period);

        Chart chart = chartRepository
            .findTopByChartTypeAndPeriodOrderByGeneratedTimeDesc(type, period)
            .orElseThrow(() -> new ApiException(
                ErrorCode.NOT_FOUND,
                "Chart not found for type=" + type + ", period=" + period
            ));

        List<ChartEntry> entries = switch (type) {
            case "song" -> songEntries(chart.getId());
            case "artist" -> artistEntries(chart.getId());
            case "listener" -> listenerEntries(chart.getId());
            default -> throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid chart type: " + type);
        };

        return new ChartResponse(
            chart.getId(),
            chart.getChartType(),
            chart.getPeriod(),
            chart.getGeneratedTime(),
            entries
        );
    }

    public ChartLatestResponse getLatest() {
        return chartRepository.findTopByOrderByGeneratedTimeDesc()
            .map(chart -> new ChartLatestResponse(chart.getGeneratedTime()))
            .orElse(new ChartLatestResponse(null));
    }

    private List<ChartEntry> songEntries(Integer chartId) {
        List<Map<String, Object>> rows = chartQueryRepository.getSongEntries(chartId);

        if (rows.isEmpty()) {
            return List.of();
        }

        List<Integer> songIds = rows.stream()
            .map(row -> ((Number) row.get("song_id")).intValue())
            .toList();

        Map<Integer, SongSummary> songs = catalogQueryApi.findSongs(songIds);

        List<ChartEntry> entries = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            int songId = ((Number) row.get("song_id")).intValue();
            SongSummary song = songs.get(songId);

            if (song == null) {
                continue;
            }

            int rank = ((Number) row.get("chart_rank")).intValue();
            Integer previousRank = toInteger(row.get("previous_rank"));

            entries.add(new ChartEntry(
                rank,
                previousRank,
                movement(previousRank, rank),
                ((Number) row.get("total_stream")).intValue(),
                ((Number) row.get("distinct_listener")).intValue(),
                ((Number) row.get("total_listening_time")).intValue(),
                toLocalDateTime(row.get("reached_time")),
                song,
                null,
                null
            ));
        }

        return entries;
    }

    private List<ChartEntry> artistEntries(Integer chartId) {
        List<Map<String, Object>> rows = chartQueryRepository.getArtistEntries(chartId);

        if (rows.isEmpty()) {
            return List.of();
        }

        List<Integer> artistIds = rows.stream()
            .map(row -> ((Number) row.get("artist_id")).intValue())
            .toList();

        Map<Integer, ArtistSummary> artists = catalogQueryApi.findArtists(artistIds);

        List<ChartEntry> entries = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            int artistId = ((Number) row.get("artist_id")).intValue();
            ArtistSummary artist = artists.get(artistId);

            if (artist == null) {
                continue;
            }

            int rank = ((Number) row.get("chart_rank")).intValue();
            Integer previousRank = toInteger(row.get("previous_rank"));

            entries.add(new ChartEntry(
                rank,
                previousRank,
                movement(previousRank, rank),
                ((Number) row.get("total_stream")).intValue(),
                ((Number) row.get("distinct_listener")).intValue(),
                ((Number) row.get("total_listening_time")).intValue(),
                toLocalDateTime(row.get("reached_time")),
                null,
                artist,
                null
            ));
        }

        return entries;
    }

    private List<ChartEntry> listenerEntries(Integer chartId) {
        List<Map<String, Object>> rows = chartQueryRepository.getListenerEntries(chartId);

        if (rows.isEmpty()) {
            return List.of();
        }

        List<Integer> userIds = rows.stream()
            .map(row -> ((Number) row.get("user_id")).intValue())
            .toList();

        Map<Integer, UserSummary> users = userQueryApi.findByIds(userIds);

        List<ChartEntry> entries = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            int userId = ((Number) row.get("user_id")).intValue();
            UserSummary user = users.get(userId);

            if (user == null) {
                continue;
            }

            int rank = ((Number) row.get("chart_rank")).intValue();
            Integer previousRank = toInteger(row.get("previous_rank"));

            entries.add(new ChartEntry(
                rank,
                previousRank,
                movement(previousRank, rank),
                ((Number) row.get("total_stream")).intValue(),
                null,
                ((Number) row.get("total_listening_time")).intValue(),
                toLocalDateTime(row.get("reached_time")),
                null,
                null,
                user
            ));
        }

        return entries;
    }

    static String movement(Integer previousRank, int rank) {
        if (previousRank == null) {
            return "new";
        }

        if (previousRank > rank) {
            return "up";
        }

        if (previousRank < rank) {
            return "down";
        }

        return "same";
    }

    private void validateType(String type) {
        if (!CHART_TYPES.contains(type)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid chart type: " + type);
        }
    }

    private void validatePeriod(String period) {
        if (!CHART_PERIODS.contains(period)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Invalid chart period: " + period);
        }
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }

        return ((Number) value).intValue();
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime;
        }

        if (value instanceof java.sql.Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }

        if (value instanceof java.time.OffsetDateTime offsetDateTime) {
            return offsetDateTime.toLocalDateTime();
        }

        return LocalDateTime.parse(value.toString());
    }
}
