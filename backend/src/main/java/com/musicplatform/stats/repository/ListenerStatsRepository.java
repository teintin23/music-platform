package com.musicplatform.stats.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Native SQL queries for listener stats.
 * Ngoại lệ AGENTS.md §4: stats được đọc mọi bảng bằng native SQL.
 */
@Repository
public class ListenerStatsRepository {

    private final JdbcTemplate jdbc;

    public ListenerStatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Rule 13: History gồm TẤT CẢ plays (không lọc second_listened).
     */
    public List<Map<String, Object>> findHistory(int userId, LocalDateTime from, LocalDateTime to,
                                                  int page, int size) {
        String sql = """
            SELECT p.play_id, p.started_time, p.second_listened, p.song_id
            FROM play p
            WHERE p.user_id = ?
              AND p.started_time >= ?
              AND p.started_time < ?
            ORDER BY p.started_time DESC
            LIMIT ? OFFSET ?
            """;
        return jdbc.queryForList(sql, userId, from, to, size, page * size);
    }

    public long countHistory(int userId, LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT COUNT(*) FROM play p
            WHERE p.user_id = ?
              AND p.started_time >= ?
              AND p.started_time < ?
            """;
        Long count = jdbc.queryForObject(sql, Long.class, userId, from, to);
        return count == null ? 0 : count;
    }

    /**
     * Rule 13: Summary chỉ tính stream (second_listened >= 15).
     */
    public Map<String, Object> countStreamsAndListeningTime(int userId, LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT
                COUNT(*) AS total_streams,
                COALESCE(SUM(second_listened), 0) AS total_listening_sec
            FROM play
            WHERE user_id = ?
              AND second_listened >= 15
              AND started_time >= ?
              AND started_time < ?
            """;
        List<Map<String, Object>> rows = jdbc.queryForList(sql, userId, from, to);
        return rows.isEmpty() ? Map.of("total_streams", 0L, "total_listening_sec", 0L) : rows.get(0);
    }

    public List<Map<String, Object>> findTopSongs(int userId, LocalDateTime from, LocalDateTime to, int limit) {
        String sql = """
            SELECT p.song_id, COUNT(*) AS streams
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            WHERE p.user_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            GROUP BY p.song_id
            ORDER BY streams DESC
            LIMIT ?
            """;
        return jdbc.queryForList(sql, userId, from, to, limit);
    }

    public List<Map<String, Object>> findTopArtists(int userId, LocalDateTime from, LocalDateTime to, int limit) {
        String sql = """
            SELECT sa.artist_id, COUNT(*) AS streams
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            JOIN song_artist sa ON p.song_id = sa.song_id
            JOIN artist a ON sa.artist_id = a.artist_id
            WHERE p.user_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
              AND a.removed_time IS NULL
            GROUP BY sa.artist_id
            ORDER BY streams DESC
            LIMIT ?
            """;
        return jdbc.queryForList(sql, userId, from, to, limit);
    }

    public List<Map<String, Object>> findTopGenres(int userId, LocalDateTime from, LocalDateTime to, int limit) {
        String sql = """
            SELECT sg.genre_id, COUNT(*) AS streams
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            JOIN song_genre sg ON p.song_id = sg.song_id
            JOIN genre g ON sg.genre_id = g.genre_id
            WHERE p.user_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            GROUP BY sg.genre_id
            ORDER BY streams DESC
            LIMIT ?
            """;
        return jdbc.queryForList(sql, userId, from, to, limit);
    }

    /**
     * Lấy rank của listener trên chart_listener cùng kỳ (nếu có).
     */
    public Integer findListenerChartRank(int userId, String period, LocalDateTime generatedTime) {
        String sql = """
            SELECT cl.chart_rank
            FROM chart_listener cl
            JOIN chart c ON cl.chart_id = c.chart_id
            WHERE cl.user_id = ?
              AND c.chart_type = 'listener'
              AND c.period = ?
              AND c.generated_time = ?
            LIMIT 1
            """;
        List<Integer> ranks = jdbc.queryForList(sql, Integer.class, userId, period, generatedTime);
        return ranks.isEmpty() ? null : ranks.get(0);
    }

    /**
     * Listening time theo granularity (day/week/month).
     * Chỉ tính stream (>= 15s).
     */
    public List<Map<String, Object>> findListeningTimeBuckets(int userId, String granularity,
                                                               LocalDateTime from, LocalDateTime to) {
        String bucketExpr = switch (granularity) {
            case "day" -> "TO_CHAR(p.started_time, 'YYYY-MM-DD')";
            case "week" -> "TO_CHAR(DATE_TRUNC('week', p.started_time), 'IYYY') || '-W' || TO_CHAR(DATE_TRUNC('week', p.started_time), 'IW')";
            case "month" -> "TO_CHAR(p.started_time, 'YYYY-MM')";
            default -> throw new IllegalArgumentException("Invalid granularity: " + granularity);
        };

        String sql = """
            SELECT
                %s AS bucket,
                COALESCE(SUM(p.second_listened), 0) AS seconds
            FROM play p
            WHERE p.user_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
            GROUP BY bucket
            ORDER BY bucket ASC
            """.formatted(bucketExpr);

        return jdbc.queryForList(sql, userId, from, to);
    }
}
