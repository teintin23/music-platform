package com.musicplatform.stats.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class AdminStatsRepository {

    private final JdbcTemplate jdbc;

    public AdminStatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long countTotalUsers() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM app_user", Long.class);
        return count == null ? 0 : count;
    }

    public long countTotalSongs() {
        Long count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM song WHERE removed_time IS NULL", Long.class);
        return count == null ? 0 : count;
    }

    public Map<String, Object> countPlaysAndStreams(LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT
                COUNT(*) AS total_plays,
                COALESCE(SUM(CASE WHEN second_listened >= 15 THEN 1 ELSE 0 END), 0) AS total_streams
            FROM play
            WHERE started_time >= ? AND started_time < ?
            """;
        List<Map<String, Object>> rows = jdbc.queryForList(sql, from, to);
        return rows.isEmpty() ? Map.of("total_plays", 0L, "total_streams", 0L) : rows.get(0);
    }

    public long countDailyActiveUsers(LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT COUNT(DISTINCT user_id) FROM play
            WHERE started_time >= ? AND started_time < ?
            """;
        Long count = jdbc.queryForObject(sql, Long.class, from, to);
        return count == null ? 0 : count;
    }

    public List<Map<String, Object>> getStreamsPerDay(LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT
                TO_CHAR(started_time, 'YYYY-MM-DD') AS date,
                COUNT(*) AS streams
            FROM play
            WHERE second_listened >= 15
              AND started_time >= ?
              AND started_time < ?
            GROUP BY TO_CHAR(started_time, 'YYYY-MM-DD')
            ORDER BY date ASC
            """;
        return jdbc.queryForList(sql, from, to);
    }

    public List<Map<String, Object>> getTopSongs(LocalDateTime from, LocalDateTime to, int limit) {
        String sql = """
            SELECT
                p.song_id,
                COUNT(*) AS streams,
                COUNT(DISTINCT p.user_id) AS listeners,
                COALESCE(SUM(p.second_listened), 0) AS total_listening_sec
            FROM play p
            JOIN song s ON p.song_id = s.song_id
            WHERE p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            GROUP BY p.song_id
            ORDER BY streams DESC
            LIMIT ?
            """;
        return jdbc.queryForList(sql, from, to, limit);
    }

    public List<Map<String, Object>> getRecentPlays(int limit) {
        String sql = """
            SELECT p.play_id, p.user_id, p.song_id, p.started_time, p.second_listened
            FROM play p
            ORDER BY p.started_time DESC
            LIMIT ?
            """;
        return jdbc.queryForList(sql, limit);
    }

    /**
     * Generate a complete date range from 'from' to 'to' to fill in gaps.
     * This ensures streams-per-day returns every day, even days with 0 streams.
     */
    public List<LocalDate> generateDateRange(LocalDate from, LocalDate to) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = from;
        while (!current.isAfter(to)) {
            dates.add(current);
            current = current.plusDays(1);
        }
        return dates;
    }

    public long countTotalArtists() {
        Long count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM artist WHERE removed_time IS NULL", Long.class);
        return count == null ? 0 : count;
    }

    public List<Map<String, Object>> getArtistFollowerStats(int page, int size) {
        String sql = """
            SELECT
                a.artist_id,
                COUNT(f.user_id) AS follower_count,
                COALESCE(SUM(CASE WHEN f.followed_time >= NOW() - INTERVAL '7 days' THEN 1 ELSE 0 END), 0) AS new_followers_7d,
                COALESCE(SUM(CASE WHEN f.followed_time >= NOW() - INTERVAL '30 days' THEN 1 ELSE 0 END), 0) AS new_followers_30d
            FROM artist a
            LEFT JOIN follow f ON a.artist_id = f.artist_id
            WHERE a.removed_time IS NULL
            GROUP BY a.artist_id
            ORDER BY follower_count DESC
            LIMIT ? OFFSET ?
            """;
        return jdbc.queryForList(sql, size, page * size);
    }

    public long countFollowersForArtist(int artistId) {
        Long count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM follow WHERE artist_id = ?", Long.class, artistId);
        return count == null ? 0 : count;
    }

    public List<Map<String, Object>> getFollowersForArtist(int artistId, int page, int size) {
        String sql = """
            SELECT user_id, followed_time
            FROM follow
            WHERE artist_id = ?
            ORDER BY followed_time DESC
            LIMIT ? OFFSET ?
            """;
        return jdbc.queryForList(sql, artistId, size, page * size);
    }
}
