package com.musicplatform.stats.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class ArtistStatsRepository {

    private final JdbcTemplate jdbc;

    public ArtistStatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long countTotalStreams(int artistId, LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT COUNT(*)
            FROM play p
            JOIN song_artist sa ON p.song_id = sa.song_id
            JOIN song s ON p.song_id = s.song_id
            WHERE sa.artist_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            """;
        Long count = jdbc.queryForObject(sql, Long.class, artistId, from, to);
        return count == null ? 0 : count;
    }

    public long countMonthlyListeners(int artistId) {
        String sql = """
            SELECT COUNT(DISTINCT p.user_id)
            FROM play p
            JOIN song_artist sa ON p.song_id = sa.song_id
            JOIN song s ON p.song_id = s.song_id
            WHERE sa.artist_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= NOW() - INTERVAL '30 days'
              AND p.started_time < NOW()
              AND s.removed_time IS NULL
            """;
        Long count = jdbc.queryForObject(sql, Long.class, artistId);
        return count == null ? 0 : count;
    }

    public long countFollowers(int artistId) {
        String sql = "SELECT COUNT(*) FROM follow WHERE artist_id = ?";
        Long count = jdbc.queryForObject(sql, Long.class, artistId);
        return count == null ? 0 : count;
    }

    public long countNewFollowers(int artistId, int days) {
        String sql = """
            SELECT COUNT(*) FROM follow
            WHERE artist_id = ?
              AND followed_time >= NOW() - (? || ' days')::interval
            """;
        Long count = jdbc.queryForObject(sql, Long.class, artistId, days);
        return count == null ? 0 : count;
    }

    public List<Map<String, Object>> getArtistChartPositions(int artistId) {
        String sql = """
            SELECT c.period, ca.chart_rank as rank
            FROM chart c
            JOIN chart_artist ca ON c.chart_id = ca.chart_id
            WHERE ca.artist_id = ?
              AND c.chart_type = 'artist'
              AND c.generated_time = (
                  SELECT MAX(generated_time) FROM chart c2 
                  WHERE c2.chart_type = 'artist' AND c2.period = c.period
              )
            """;
        return jdbc.queryForList(sql, artistId);
    }

    public List<Map<String, Object>> getSongChartPositions(int artistId) {
        String sql = """
            SELECT c.period, cs.song_id, MIN(cs.chart_rank) as rank
            FROM chart c
            JOIN chart_song cs ON c.chart_id = cs.chart_id
            JOIN song_artist sa ON cs.song_id = sa.song_id
            WHERE sa.artist_id = ?
              AND c.chart_type = 'song'
              AND c.generated_time = (
                  SELECT MAX(generated_time) FROM chart c2 
                  WHERE c2.chart_type = 'song' AND c2.period = c.period
              )
            GROUP BY c.period, cs.song_id
            """;
        return jdbc.queryForList(sql, artistId);
    }

    public List<Map<String, Object>> getArtistSongStats(int artistId, LocalDateTime from, LocalDateTime to, LocalDateTime prevFrom, LocalDateTime prevTo) {
        return jdbc.queryForList("""
            WITH CurrentStats AS (
                SELECT sa.song_id, COUNT(*) as streams FROM play p JOIN song_artist sa ON p.song_id = sa.song_id
                JOIN song s ON p.song_id = s.song_id
                WHERE sa.artist_id = ? AND p.second_listened >= 15 AND p.started_time >= ? AND p.started_time < ? AND s.removed_time IS NULL GROUP BY sa.song_id
            ),
            PreviousStats AS (
                SELECT sa.song_id, COUNT(*) as prev_streams FROM play p JOIN song_artist sa ON p.song_id = sa.song_id
                JOIN song s ON p.song_id = s.song_id
                WHERE sa.artist_id = ? AND p.second_listened >= 15 AND p.started_time >= ? AND p.started_time < ? AND s.removed_time IS NULL GROUP BY sa.song_id
            ),
            AllRelevantSongs AS (SELECT DISTINCT song_id FROM CurrentStats UNION SELECT DISTINCT song_id FROM PreviousStats),
            Ranked AS (
                SELECT ars.song_id, COALESCE(cs.streams, 0) as streams, COALESCE(ps.prev_streams, 0) as prev_streams,
                ROW_NUMBER() OVER (ORDER BY COALESCE(cs.streams, 0) DESC, ars.song_id ASC) as rank,
                ROW_NUMBER() OVER (ORDER BY COALESCE(ps.prev_streams, 0) DESC, ars.song_id ASC) as prev_rank
                FROM AllRelevantSongs ars LEFT JOIN CurrentStats cs ON ars.song_id = cs.song_id LEFT JOIN PreviousStats ps ON ars.song_id = ps.song_id
            )
            SELECT song_id, streams, prev_streams, rank, CASE WHEN prev_streams > 0 THEN prev_rank ELSE NULL END as prev_rank FROM Ranked ORDER BY rank ASC LIMIT 10
            """, artistId, from, to, artistId, prevFrom, prevTo);
    }

    public List<Map<String, Object>> getStreamsByHour(int artistId, LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT 
                CAST(EXTRACT(HOUR FROM p.started_time AT TIME ZONE 'Asia/Ho_Chi_Minh') AS INTEGER) as hour, 
                COUNT(*) as streams
            FROM play p
            JOIN song_artist sa ON p.song_id = sa.song_id
            JOIN song s ON p.song_id = s.song_id
            WHERE sa.artist_id = ?
              AND p.second_listened >= 15
              AND p.started_time >= ?
              AND p.started_time < ?
              AND s.removed_time IS NULL
            GROUP BY CAST(EXTRACT(HOUR FROM p.started_time AT TIME ZONE 'Asia/Ho_Chi_Minh') AS INTEGER)
            ORDER BY hour ASC
            """;
        return jdbc.queryForList(sql, artistId, from, to);
    }

    public List<Map<String, Object>> getFollowers(int artistId, int page, int size) {
        String sql = """
            SELECT f.user_id, f.followed_time
            FROM follow f
            WHERE f.artist_id = ?
            ORDER BY f.followed_time DESC
            LIMIT ? OFFSET ?
            """;
        return jdbc.queryForList(sql, artistId, size, page * size);
    }

    public long countTotalFollowersForPage(int artistId) {
        String sql = "SELECT COUNT(*) FROM follow WHERE artist_id = ?";
        Long count = jdbc.queryForObject(sql, Long.class, artistId);
        return count == null ? 0 : count;
    }
}
