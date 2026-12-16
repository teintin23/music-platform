package com.musicplatform.chart.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class ChartQueryRepository {

    private final JdbcTemplate jdbcTemplate;

    public ChartQueryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> querySongChartData(LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT
                p.song_id,
                COUNT(*) AS total_stream,
                COUNT(DISTINCT p.user_id) AS distinct_listener,
                SUM(p.second_listened) AS total_listening_time,
                MAX(p.started_time) AS reached_time
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            WHERE p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            GROUP BY p.song_id
            ORDER BY
                total_stream DESC,
                distinct_listener DESC,
                reached_time ASC,
                p.song_id ASC
            LIMIT 10
            """;

        return jdbcTemplate.queryForList(sql, from, to);
    }

    public List<Map<String, Object>> queryArtistChartData(LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT
                sa.artist_id,
                COUNT(*) AS total_stream,
                COUNT(DISTINCT p.user_id) AS distinct_listener,
                SUM(p.second_listened) AS total_listening_time,
                MAX(p.started_time) AS reached_time
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            JOIN song_artist sa ON p.song_id = sa.song_id
            JOIN artist a ON sa.artist_id = a.artist_id
            WHERE p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
              AND a.removed_time IS NULL
            GROUP BY sa.artist_id
            ORDER BY
                total_stream DESC,
                distinct_listener DESC,
                reached_time ASC,
                sa.artist_id ASC
            LIMIT 10
            """;

        return jdbcTemplate.queryForList(sql, from, to);
    }

    public List<Map<String, Object>> queryListenerChartData(LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT
                p.user_id,
                COUNT(*) AS total_stream,
                SUM(p.second_listened) AS total_listening_time,
                MAX(p.started_time) AS reached_time
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            WHERE p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            GROUP BY p.user_id
            ORDER BY
                total_stream DESC,
                reached_time ASC,
                p.user_id ASC
            LIMIT 10
            """;

        return jdbcTemplate.queryForList(sql, from, to);
    }

    /**
     * Rule 24:
     * Lấy rank của các item trong chart gần nhất trước đó cùng type + period.
     */
    public Map<Integer, Integer> getPreviousRanks(String type, Integer chartId) {
        String sql = switch (type) {
            case "song" -> "SELECT song_id, chart_rank FROM chart_song WHERE chart_id = ?";
            case "artist" -> "SELECT artist_id, chart_rank FROM chart_artist WHERE chart_id = ?";
            case "listener" -> "SELECT user_id, chart_rank FROM chart_listener WHERE chart_id = ?";
            default -> throw new IllegalArgumentException("Unknown chart type: " + type);
        };

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, chartId);

        return rows.stream().collect(Collectors.toMap(
            row -> ((Number) row.get(switch (type) {
                case "song" -> "song_id";
                case "artist" -> "artist_id";
                case "listener" -> "user_id";
                default -> throw new IllegalStateException();
            })).intValue(),
            row -> ((Number) row.get("chart_rank")).intValue()
        ));
    }
}