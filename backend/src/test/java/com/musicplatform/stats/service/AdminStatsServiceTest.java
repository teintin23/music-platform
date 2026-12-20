package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.stats.dto.*;
import com.musicplatform.stats.repository.AdminStatsRepository;
import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminStatsServiceTest {

    @Mock
    private AdminStatsRepository statsRepo;

    @Mock
    private CatalogQueryApi catalog;

    @Mock
    private UserQueryApi userQueryApi;

    @InjectMocks
    private AdminStatsService service;

    @Test
    void getOverview_returnsCorrectTotals() {
        LocalDateTime from = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 12, 31, 23, 59);

        when(statsRepo.countTotalUsers()).thenReturn(100L);
        when(statsRepo.countTotalSongs()).thenReturn(50L);
        when(statsRepo.countPlaysAndStreams(from, to)).thenReturn(Map.of(
            "total_plays", 1000L,
            "total_streams", 700L
        ));
        when(statsRepo.countDailyActiveUsers(from, to)).thenReturn(42L);

        AdminOverview overview = service.getOverview(from, to);

        assertEquals(100L, overview.totalUsers());
        assertEquals(50L, overview.totalSongs());
        assertEquals(1000L, overview.totalPlays());
        assertEquals(700L, overview.totalStreams());
        assertEquals(42L, overview.dailyActiveUsers());
    }

    @Test
    void getStreamsPerDay_fillsGapsWithZeros() {
        LocalDateTime from = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 12, 5, 23, 59);

        // Only Dec 2 and Dec 4 have streams
        when(statsRepo.getStreamsPerDay(from, to)).thenReturn(List.of(
            Map.of("date", "2026-12-02", "streams", 10L),
            Map.of("date", "2026-12-04", "streams", 25L)
        ));

        when(statsRepo.generateDateRange(from.toLocalDate(), to.toLocalDate())).thenReturn(
            List.of(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2),
                LocalDate.of(2026, 12, 3),
                LocalDate.of(2026, 12, 4),
                LocalDate.of(2026, 12, 5)
            )
        );

        List<StreamsPerDay> result = service.getStreamsPerDay(from, to);

        assertEquals(5, result.size(), "Should return 5 days");
        assertEquals(0L, result.get(0).streams(), "Dec 1 should have 0 streams");
        assertEquals(10L, result.get(1).streams(), "Dec 2 should have 10 streams");
        assertEquals(0L, result.get(2).streams(), "Dec 3 should have 0 streams");
        assertEquals(25L, result.get(3).streams(), "Dec 4 should have 25 streams");
        assertEquals(0L, result.get(4).streams(), "Dec 5 should have 0 streams");
    }

    @Test
    void getTopSongs_mapsSongSummaries() {
        LocalDateTime from = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 12, 31, 23, 59);

        when(statsRepo.getTopSongs(from, to, 10)).thenReturn(List.of(
            Map.of("song_id", 1, "streams", 100L, "listeners", 50L, "total_listening_sec", 2500L)
        ));

        SongSummary mockSong = new SongSummary(1, "Test Song", 30, null, "http://test.mp3", null, List.of(), LocalDateTime.now());
        when(catalog.findSongs(List.of(1))).thenReturn(Map.of(1, mockSong));

        List<TopSongAdmin> result = service.getTopSongs(from, to, 10);

        assertEquals(1, result.size());
        assertEquals("Test Song", result.get(0).song().title());
        assertEquals(100L, result.get(0).streams());
        assertEquals(50L, result.get(0).listeners());
        assertEquals(2500L, result.get(0).totalListeningSec());
    }

    @Test
    void getRecentPlays_includesUserInfo() {
        when(statsRepo.getRecentPlays(50)).thenReturn(List.of(
            Map.of("play_id", 1L, "user_id", 10, "song_id", 100, "started_time", "2026-12-20T10:00:00", "second_listened", 20)
        ));

        SongSummary mockSong = new SongSummary(100, "Song", 30, null, "http://test.mp3", null, List.of(), LocalDateTime.now());
        UserSummary mockUser = new UserSummary(10, "testuser");

        when(catalog.findSongs(List.of(100))).thenReturn(Map.of(100, mockSong));
        when(userQueryApi.findByIds(List.of(10))).thenReturn(Map.of(10, mockUser));

        List<RecentPlay> result = service.getRecentPlays(50);

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).user().username());
        assertEquals("Song", result.get(0).song().title());
        assertTrue(result.get(0).isStream());
    }
}
