package com.musicplatform.chart.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.chart.entity.Chart;
import com.musicplatform.chart.repository.ChartRepository;
import com.musicplatform.chart.scheduler.ChartScheduler;
import com.musicplatform.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@Sql(statements = {
    "DELETE FROM chart_listener",
    "DELETE FROM chart_artist",
    "DELETE FROM chart_song",
    "DELETE FROM chart",
    "DELETE FROM playlist_song",
    "DELETE FROM liked_song",
    "DELETE FROM follow",
    "DELETE FROM play",
    "DELETE FROM song_genre",
    "DELETE FROM song_artist",
    "DELETE FROM song",
    "DELETE FROM album",
    "DELETE FROM playlist",
    "DELETE FROM artist",
    "DELETE FROM genre",
    "DELETE FROM app_user"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ChartBuilderTest {

    @Autowired
    private ChartBuilder chartBuilder;

    @Autowired
    private ChartRepository chartRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private CatalogQueryApi catalogQueryApi;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @MockitoBean
    private ChartScheduler chartScheduler;

    private static final LocalDateTime FIXED_NOW = LocalDateTime.of(2026, 12, 13, 12, 0);

    private int userId1, userId2;
    private int artistId1, artistId2;
    private int songId1, songId2, songId3;
    private int genreId;

    @BeforeEach
    void setUp() {
        userId1 = create_user("listener1", "listener");
        userId2 = create_user("listener2", "listener");

        artistId1 = create_artist(userId1, "Artist One");
        artistId2 = create_artist(userId2, "Artist Two");

        songId1 = create_song("Song One", 30);
        songId2 = create_song("Song Two (Collab)", 30);
        songId3 = create_song("Song Three", 30);

        link_song_artist(songId1, artistId1, "main");
        link_song_artist(songId2, artistId1, "main");
        link_song_artist(songId2, artistId2, "featured");
        link_song_artist(songId3, artistId2, "main");

        genreId = create_genre("Pop");
        link_song_genre(songId1, genreId);
        link_song_genre(songId2, genreId);
        link_song_genre(songId3, genreId);
    }

    private int create_user(String username, String role) {
        String hash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        String sql = "INSERT INTO app_user (username, email, password_hash, role) VALUES (?, ?, ?, ?) RETURNING user_id";
        return jdbcTemplate.queryForObject(sql, Integer.class, username, username + "@test.com", hash, role);
    }

    private int create_artist(int userId, String name) {
        String sql = "INSERT INTO artist (artist_id, artist_name) VALUES (?, ?) RETURNING artist_id";
        return jdbcTemplate.queryForObject(sql, Integer.class, userId, name);
    }

    private int create_song(String title, int duration) {
        String sql = """
            INSERT INTO song (title, duration, file_url, uploaded_time)
            VALUES (?, ?, 'songs/test.mp3', ?)
            RETURNING song_id
            """;

        return jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            title,
            duration,
            FIXED_NOW.minusDays(60)
        );
    }

    private void link_song_artist(int songId, int artistId, String role) {
        jdbcTemplate.update(
            "INSERT INTO song_artist (song_id, artist_id, credit_role) VALUES (?, ?, ?)",
            songId,
            artistId,
            role
        );
    }

    private int create_genre(String name) {
        String uniqueName = name + "_" + System.nanoTime();
        String sql = "INSERT INTO genre (genre_name) VALUES (?) RETURNING genre_id";
        return jdbcTemplate.queryForObject(sql, Integer.class, uniqueName);
    }

    private void link_song_genre(int songId, int genreId) {
        jdbcTemplate.update(
            "INSERT INTO song_genre (song_id, genre_id) VALUES (?, ?)",
            songId,
            genreId
        );
    }

    // Khoá play là (user_id, song_id, started_time): một lượt nghe lặp lại cùng user, cùng bài phải có
    // thời điểm riêng. Chỉ lượt trùng mới bị lệch thêm từng giây; lượt khác giữ đúng thời điểm (test biên).
    private final Set<String> playKeys = new HashSet<>();

    private void create_play(int userId, int songId, int secondListened, LocalDateTime startedTime) {
        LocalDateTime at = startedTime;
        while (!playKeys.add(userId + "/" + songId + "/" + at)) {
            at = at.plusSeconds(1);
        }
        jdbcTemplate.update(
            "INSERT INTO play (user_id, song_id, started_time, second_listened) VALUES (?, ?, ?, ?)",
            userId,
            songId,
            at,
            secondListened
        );
    }

    private void removeSong(int adminId, int songId) {
        jdbcTemplate.update(
            "UPDATE song SET removed_by = ? WHERE song_id = ?",
            adminId,
            songId
        );
    }

    private void removeArtist(int adminId, int artistId) {
        jdbcTemplate.update(
            "UPDATE artist SET removed_by = ? WHERE artist_id = ?",
            adminId,
            artistId
        );
    }

    private Chart findLatestChart(String type, String period) {
        List<Chart> allCharts = chartRepository.findAll();

        return allCharts.stream()
            .filter(c ->
                c.getChartType().equalsIgnoreCase(type)
                    && c.getPeriod().equalsIgnoreCase(period)
            )
            .max(Comparator.comparing(Chart::getGeneratedTime).thenComparing(Chart::getId))
            .orElseThrow(() -> new AssertionError(
                "No chart found for type=" + type + ", period=" + period
                    + ". Total charts in DB: " + allCharts.size()
            ));
    }

    @Test
    void buildChart_rule13_playUnder15s_notCounted() {
        LocalDateTime tenDaysAgo = FIXED_NOW.minusDays(10);

        create_play(userId1, songId1, 14, tenDaysAgo);
        create_play(userId1, songId2, 15, tenDaysAgo);

        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("song", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT song_id, total_stream FROM chart_song WHERE chart_id = ? ORDER BY chart_rank ASC",
            chart.getId()
        );

        assertEquals(1, entries.size(), "Only Song 2 should appear in chart");
        assertEquals(songId2, ((Number) entries.get(0).get("song_id")).intValue());
        assertEquals(1, ((Number) entries.get(0).get("total_stream")).intValue());
    }

    @Test
    void buildChart_rule22_collabCountsForBothArtists() {
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        create_play(userId1, songId2, 20, fiveDaysAgo);
        create_play(userId2, songId2, 20, fiveDaysAgo);

        chartBuilder.buildChartForPeriod("artist", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("artist", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            """
            SELECT artist_id, total_stream, distinct_listener
            FROM chart_artist
            WHERE chart_id = ?
            ORDER BY chart_rank ASC
            """,
            chart.getId()
        );

        assertEquals(2, entries.size(), "Both artists should appear");

        for (Map<String, Object> entry : entries) {
            int artistId = ((Number) entry.get("artist_id")).intValue();
            assertTrue(artistId == artistId1 || artistId == artistId2);
            assertEquals(2, ((Number) entry.get("total_stream")).intValue(), "Each artist gets full stream count");
            assertEquals(2, ((Number) entry.get("distinct_listener")).intValue());
        }
    }

    @Test
    void buildChart_rule23_tieBreaker_distinctListener_then_reachedTime() {
        LocalDateTime tenDaysAgo = FIXED_NOW.minusDays(10);
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        create_play(userId1, songId1, 20, tenDaysAgo);
        create_play(userId1, songId1, 20, fiveDaysAgo);

        create_play(userId1, songId2, 20, tenDaysAgo);
        create_play(userId2, songId2, 20, tenDaysAgo);

        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("song", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            """
            SELECT song_id, chart_rank, distinct_listener
            FROM chart_song
            WHERE chart_id = ?
            ORDER BY chart_rank ASC
            """,
            chart.getId()
        );

        assertEquals(2, entries.size());

        assertEquals(songId2, ((Number) entries.get(0).get("song_id")).intValue());
        assertEquals(1, ((Number) entries.get(0).get("chart_rank")).intValue());
        assertEquals(2, ((Number) entries.get(0).get("distinct_listener")).intValue());

        assertEquals(songId1, ((Number) entries.get(1).get("song_id")).intValue());
        assertEquals(2, ((Number) entries.get(1).get("chart_rank")).intValue());
        assertEquals(1, ((Number) entries.get(1).get("distinct_listener")).intValue());
    }

    @Test
    void buildChart_rule24_previousRank_correct_and_null_for_new() {
        LocalDateTime tenDaysAgo = FIXED_NOW.minusDays(10);
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        create_play(userId1, songId1, 20, tenDaysAgo);
        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart firstChart = findLatestChart("song", "all_time");

        List<Map<String, Object>> firstEntries = jdbcTemplate.queryForList(
            "SELECT song_id, chart_rank FROM chart_song WHERE chart_id = ?",
            firstChart.getId()
        );

        assertEquals(1, firstEntries.size());
        assertEquals(songId1, ((Number) firstEntries.get(0).get("song_id")).intValue());
        assertEquals(1, ((Number) firstEntries.get(0).get("chart_rank")).intValue());

        LocalDateTime now2 = FIXED_NOW.plusDays(1);
        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), now2);

        Chart secondChart = findLatestChart("song", "all_time");
        assertNotEquals(firstChart.getId(), secondChart.getId(), "Should be a new chart");

        List<Map<String, Object>> secondEntries = jdbcTemplate.queryForList(
            "SELECT song_id, chart_rank, previous_rank FROM chart_song WHERE chart_id = ?",
            secondChart.getId()
        );

        assertEquals(1, secondEntries.size());
        assertEquals(songId1, ((Number) secondEntries.get(0).get("song_id")).intValue());
        assertEquals(1, ((Number) secondEntries.get(0).get("chart_rank")).intValue());
        assertEquals(
            1,
            ((Number) secondEntries.get(0).get("previous_rank")).intValue(),
            "Rule 24: previous rank preserved"
        );

        create_play(userId2, songId2, 20, fiveDaysAgo);
        create_play(userId2, songId2, 20, fiveDaysAgo);
        create_play(userId2, songId2, 20, fiveDaysAgo);

        LocalDateTime now3 = FIXED_NOW.plusDays(2);
        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), now3);

        Chart thirdChart = findLatestChart("song", "all_time");
        assertNotEquals(secondChart.getId(), thirdChart.getId(), "Should be a newer chart");

        List<Map<String, Object>> thirdEntries = jdbcTemplate.queryForList(
            """
            SELECT song_id, chart_rank, previous_rank
            FROM chart_song
            WHERE chart_id = ?
            ORDER BY chart_rank ASC
            """,
            thirdChart.getId()
        );

        assertEquals(2, thirdEntries.size());

        assertEquals(songId2, ((Number) thirdEntries.get(0).get("song_id")).intValue());
        assertEquals(1, ((Number) thirdEntries.get(0).get("chart_rank")).intValue());
        assertNull(thirdEntries.get(0).get("previous_rank"), "Rule 24: new entry has null previous_rank");

        assertEquals(songId1, ((Number) thirdEntries.get(1).get("song_id")).intValue());
        assertEquals(2, ((Number) thirdEntries.get(1).get("chart_rank")).intValue());
        assertEquals(
            1,
            ((Number) thirdEntries.get(1).get("previous_rank")).intValue(),
            "Rule 24: previous rank preserved after dropping"
        );
    }

    @Test
    void buildChart_rule27_artistListensToOwnSong_countsAsStream() {
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        // userId1 is also artistId1
        create_play(userId1, songId1, 20, fiveDaysAgo);

        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("song", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT song_id, total_stream FROM chart_song WHERE chart_id = ? ORDER BY chart_rank ASC",
            chart.getId()
        );

        assertEquals(1, entries.size(), "Artist self-listen should still count");
        assertEquals(songId1, ((Number) entries.get(0).get("song_id")).intValue());
        assertEquals(1, ((Number) entries.get(0).get("total_stream")).intValue());
    }

    @Test
    void buildChart_rule28_removedSong_notIncludedInSongChart() {
        int adminId = create_user("admin1", "admin");
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        create_play(userId1, songId1, 20, fiveDaysAgo);
        create_play(userId1, songId2, 20, fiveDaysAgo);

        removeSong(adminId, songId1);

        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("song", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT song_id FROM chart_song WHERE chart_id = ? ORDER BY chart_rank ASC",
            chart.getId()
        );

        assertEquals(1, entries.size(), "Removed song should not appear");
        assertEquals(songId2, ((Number) entries.get(0).get("song_id")).intValue());
    }

    @Test
    void buildChart_rule28_removedArtist_notIncludedInArtistChart() {
        int adminId = create_user("admin1", "admin");
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        create_play(userId1, songId1, 20, fiveDaysAgo);
        create_play(userId1, songId3, 20, fiveDaysAgo);

        removeArtist(adminId, artistId1);

        chartBuilder.buildChartForPeriod("artist", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("artist", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT artist_id FROM chart_artist WHERE chart_id = ? ORDER BY chart_rank ASC",
            chart.getId()
        );

        assertEquals(1, entries.size(), "Removed artist should not appear");
        assertEquals(artistId2, ((Number) entries.get(0).get("artist_id")).intValue());
    }

    @Test
    void buildChart_top10_onlyTenEntriesAreKept() {
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        List<Integer> songIds = new ArrayList<>();

        for (int i = 1; i <= 11; i++) {
            int songId = create_song("Top Song " + i, 30);
            link_song_artist(songId, artistId1, "main");
            link_song_genre(songId, genreId);
            songIds.add(songId);
        }

        for (int i = 0; i < 11; i++) {
            int streamCount = i + 1;
            int songId = songIds.get(i);

            for (int j = 0; j < streamCount; j++) {
                create_play(userId1, songId, 20, fiveDaysAgo.minusMinutes(j));
            }
        }

        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("song", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT song_id FROM chart_song WHERE chart_id = ? ORDER BY chart_rank ASC",
            chart.getId()
        );

        assertEquals(10, entries.size(), "Chart must contain maximum 10 entries");

        int lowestStreamSongId = songIds.get(0);
        boolean containsLowestStreamSong = entries.stream()
            .anyMatch(row -> ((Number) row.get("song_id")).intValue() == lowestStreamSongId);

        assertFalse(containsLowestStreamSong, "Lowest-stream song should not be in top 10");

        int highestStreamSongId = songIds.get(10);
        assertEquals(
            highestStreamSongId,
            ((Number) entries.get(0).get("song_id")).intValue(),
            "Highest-stream song should rank first"
        );
    }

    @Test
    void buildChart_periodBoundary_fromInclusive_toExclusive() {
        LocalDateTime from = FIXED_NOW.minusDays(7);
        LocalDateTime to = FIXED_NOW;

        create_play(userId1, songId1, 20, from);
        create_play(userId1, songId1, 20, from.minusSeconds(1));
        create_play(userId1, songId1, 20, to.minusSeconds(1));
        create_play(userId1, songId1, 20, to);

        chartBuilder.buildChartForPeriod("song", "last_7_days", from, to);

        Chart chart = findLatestChart("song", "last_7_days");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT song_id, total_stream FROM chart_song WHERE chart_id = ?",
            chart.getId()
        );

        assertEquals(1, entries.size());
        assertEquals(songId1, ((Number) entries.get(0).get("song_id")).intValue());
        assertEquals(
            2,
            ((Number) entries.get(0).get("total_stream")).intValue(),
            "Only plays in [from, to) should be counted"
        );
    }

    @Test
    void buildChart_rule23_listenerChart_tieBreakerByReachedTime() {
        LocalDateTime tenDaysAgo = FIXED_NOW.minusDays(10);
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        // Same stream count, but user2 reaches it earlier.
        create_play(userId1, songId1, 20, fiveDaysAgo);
        create_play(userId2, songId2, 20, tenDaysAgo);

        chartBuilder.buildChartForPeriod("listener", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("listener", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT user_id FROM chart_listener WHERE chart_id = ? ORDER BY chart_rank ASC",
            chart.getId()
        );

        assertEquals(2, entries.size());

        assertEquals(
            userId2,
            ((Number) entries.get(0).get("user_id")).intValue(),
            "Earlier reached_time should rank higher"
        );

        assertEquals(
            userId1,
            ((Number) entries.get(1).get("user_id")).intValue()
        );
    }

    @Test
    void buildChart_emptyData_chartIsCreatedWithZeroEntries() {
        chartBuilder.buildChartForPeriod("artist", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        Chart chart = findLatestChart("artist", "all_time");

        List<Map<String, Object>> entries = jdbcTemplate.queryForList(
            "SELECT artist_id FROM chart_artist WHERE chart_id = ?",
            chart.getId()
        );

        assertEquals(0, entries.size(), "Chart can be created with zero entries when no streams exist");
    }

    @Test
    void buildAllCharts_createsNineCharts() {
        chartBuilder.buildAllCharts();

        assertEquals(9, chartRepository.count(), "System must build 3 types × 3 periods = 9 charts");
    }

    @Test
    void buildChart_duplicateSameGeneratedTime_isIdempotent() {
        LocalDateTime fiveDaysAgo = FIXED_NOW.minusDays(5);

        create_play(userId1, songId1, 20, fiveDaysAgo);

        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);
        chartBuilder.buildChartForPeriod("song", "all_time", FIXED_NOW.minusDays(30), FIXED_NOW);

        List<Chart> matchingCharts = chartRepository.findAll().stream()
            .filter(c -> c.getChartType().equalsIgnoreCase("song"))
            .filter(c -> c.getPeriod().equalsIgnoreCase("all_time"))
            .toList();

        assertEquals(1, matchingCharts.size(), "Duplicate chart for same generatedTime should be skipped");
    }
}