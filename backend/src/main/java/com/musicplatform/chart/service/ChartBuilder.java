package com.musicplatform.chart.service;

import com.musicplatform.chart.entity.*;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class ChartBuilder {
    private final ChartRepository chartRepository;
    private final ChartQueryRepository chartQueryRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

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
        buildChartForPeriod("song", "all_time", LocalDateTime.MIN, now);

        buildChartForPeriod("artist", "last_7_days", now.minusDays(7), now);
        buildChartForPeriod("artist", "current_month", getStartOfMonth(now), now);
        buildChartForPeriod("artist", "all_time", LocalDateTime.MIN, now);

        buildChartForPeriod("listener", "last_7_days", now.minusDays(7), now);
        buildChartForPeriod("listener", "current_month", getStartOfMonth(now), now);
        buildChartForPeriod("listener", "all_time", LocalDateTime.MIN, now);

        log.info("Charts for {} built successfully", today);
    }

    private boolean hasTodayCharts(LocalDate today) {
        LocalDateTime generatedTime = today.atStartOfDay();
        return chartRepository.findByChartTypeAndPeriodAndGeneratedTime("song", "last_7_days", generatedTime).isPresent();
    }

    private LocalDateTime getStartOfMonth(LocalDateTime now) {
        return YearMonth.from(now.toLocalDate()).atDay(1).atStartOfDay();
    }

    @Transactional
    public void buildChartForPeriod(String type, String period, LocalDateTime from, LocalDateTime to) {
        Chart chart = new Chart();
        chart.setChartType(type);
        chart.setPeriod(period);
        chart.setGeneratedTime(to.toLocalDate().atStartOfDay());
        chart = chartRepository.save(chart);

        List<Map<String, Object>> data = switch (type) {
            case "song" -> chartQueryRepository.querySongChartData(from, to);
            case "artist" -> chartQueryRepository.queryArtistChartData(from, to);
            case "listener" -> chartQueryRepository.queryListenerChartData(from, to);
            default -> throw new IllegalArgumentException("Unknown chart type: " + type);
        };

        Map<Integer, Integer> previousRanks = chartQueryRepository.getPreviousRanks(type, chart.getId());

        int rank = 1;
        for (Map<String, Object> row : data) {
            Integer id = ((Number) row.get(switch (type) {
                case "song" -> "song_id";
                case "artist" -> "artist_id";
                case "listener" -> "user_id";
                default -> throw new IllegalStateException();
            })).intValue();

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
            }
            rank++;
        }
    }
}
