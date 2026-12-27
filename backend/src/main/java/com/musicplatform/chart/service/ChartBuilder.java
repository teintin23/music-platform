package com.musicplatform.chart.service;

import com.musicplatform.chart.entity.Chart;
import com.musicplatform.chart.entity.ChartArtist;
import com.musicplatform.chart.entity.ChartListener;
import com.musicplatform.chart.entity.ChartSong;
import com.musicplatform.chart.repository.ChartQueryRepository;
import com.musicplatform.chart.repository.ChartRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChartBuilder {

    private final ChartRepository chartRepository;
    private final ChartQueryRepository chartQueryRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    /**
     * Safe lower bound for all_time charts.
     * Avoids PostgreSQL timestamp range issues with LocalDateTime.MIN.
     */
    private static final LocalDateTime ALL_TIME_START =
        LocalDateTime.of(1970, 1, 1, 0, 0, 0);

    @Transactional
    public void buildAllCharts() {
        LocalDateTime now = LocalDateTime.now(ZONE);
        LocalDate today = now.toLocalDate();

        if (hasTodayCharts(today)) {
            log.info("Charts for {} already exist, skipping", today);
            return;
        }

        log.info("Building charts for {}", today);

        buildChartForPeriod("song", "last_7_days", now.minusDays(7), now);
        buildChartForPeriod("song", "current_month", getStartOfMonth(now), now);
        buildChartForPeriod("song", "all_time", ALL_TIME_START, now);

        buildChartForPeriod("artist", "last_7_days", now.minusDays(7), now);
        buildChartForPeriod("artist", "current_month", getStartOfMonth(now), now);
        buildChartForPeriod("artist", "all_time", ALL_TIME_START, now);

        buildChartForPeriod("listener", "last_7_days", now.minusDays(7), now);
        buildChartForPeriod("listener", "current_month", getStartOfMonth(now), now);
        buildChartForPeriod("listener", "all_time", ALL_TIME_START, now);

        log.info("Charts for {} built successfully", today);
    }

    private boolean hasTodayCharts(LocalDate today) {
        LocalDateTime generatedTime = today.atStartOfDay();

        return chartRepository
            .findByChartTypeAndPeriodAndGeneratedTime("song", "last_7_days", generatedTime)
            .isPresent();
    }

    private LocalDateTime getStartOfMonth(LocalDateTime now) {
        return YearMonth.from(now.toLocalDate()).atDay(1).atStartOfDay();
    }

    @Transactional
    public void buildChartForPeriod(String type, String period, LocalDateTime from, LocalDateTime to) {
        LocalDateTime generatedTime = to.toLocalDate().atStartOfDay();

        // Idempotency: do not create duplicate chart for same type + period + generatedTime
        if (chartRepository.findByChartTypeAndPeriodAndGeneratedTime(type, period, generatedTime).isPresent()) {
            log.info(
                "Chart already exists: type={}, period={}, generatedTime={}",
                type,
                period,
                generatedTime
            );
            return;
        }

        // Rule 24: previous_rank comes from the nearest previous chart of same type + period
        Map<Integer, Integer> previousRanks = Map.of();
        Optional<Chart> previousChart = chartRepository
            .findTopByChartTypeAndPeriodAndGeneratedTimeLessThanOrderByGeneratedTimeDesc(
                type,
                period,
                generatedTime
            );

        if (previousChart.isPresent()) {
            previousRanks = chartQueryRepository.getPreviousRanks(type, previousChart.get().getId());
        }

        Chart chart = new Chart();
        chart.setChartType(type);
        chart.setPeriod(period);
        chart.setGeneratedTime(generatedTime);
        chart = chartRepository.save(chart);

        List<Map<String, Object>> data = switch (type) {
            case "song" -> chartQueryRepository.querySongChartData(from, to);
            case "artist" -> chartQueryRepository.queryArtistChartData(from, to);
            case "listener" -> chartQueryRepository.queryListenerChartData(from, to);
            default -> throw new IllegalArgumentException("Unknown chart type: " + type);
        };

        String idColumn = switch (type) {
            case "song" -> "song_id";
            case "artist" -> "artist_id";
            case "listener" -> "user_id";
            default -> throw new IllegalArgumentException("Unknown chart type: " + type);
        };

        int rank = 1;
        for (Map<String, Object> row : data) {
            Integer id = ((Number) row.get(idColumn)).intValue();
            Integer prevRank = previousRanks.get(id);

            switch (type) {
                case "song" -> {
                    ChartSong entry = new ChartSong();
                    entry.setChartId(chart.getId());
                    entry.setSongId(id);
                    entry.setChartRank(rank);
                    entry.setTotalStream(((Number) row.get("total_stream")).intValue());
                    entry.setDistinctListener(((Number) row.get("distinct_listener")).intValue());
                    entry.setTotalListeningTime(((Number) row.get("total_listening_time")).intValue());
                    entry.setReachedTime(((java.sql.Timestamp) row.get("reached_time")).toLocalDateTime());
                    entry.setPreviousRank(prevRank);
                    entityManager.persist(entry);
                }
                case "artist" -> {
                    ChartArtist entry = new ChartArtist();
                    entry.setChartId(chart.getId());
                    entry.setArtistId(id);
                    entry.setChartRank(rank);
                    entry.setTotalStream(((Number) row.get("total_stream")).intValue());
                    entry.setDistinctListener(((Number) row.get("distinct_listener")).intValue());
                    entry.setTotalListeningTime(((Number) row.get("total_listening_time")).intValue());
                    entry.setReachedTime(((java.sql.Timestamp) row.get("reached_time")).toLocalDateTime());
                    entry.setPreviousRank(prevRank);
                    entityManager.persist(entry);
                }
                case "listener" -> {
                    ChartListener entry = new ChartListener();
                    entry.setChartId(chart.getId());
                    entry.setUserId(id);
                    entry.setChartRank(rank);
                    entry.setTotalStream(((Number) row.get("total_stream")).intValue());
                    entry.setTotalListeningTime(((Number) row.get("total_listening_time")).intValue());
                    entry.setReachedTime(((java.sql.Timestamp) row.get("reached_time")).toLocalDateTime());
                    entry.setPreviousRank(prevRank);
                    entityManager.persist(entry);
                }
                default -> throw new IllegalStateException("Unknown chart type: " + type);
            }

            rank++;
        }

        // Important for tests:
        // The test queries chart_song/chart_artist/chart_listener by JdbcTemplate,
        // so flush EntityManager inside the same transaction.
        entityManager.flush();
    }
}