package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.chart.repository.ChartRepository;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.stats.dto.ListenerSummary;
import com.musicplatform.stats.dto.PlayHistoryItem;
import com.musicplatform.stats.repository.ListenerStatsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListenerStatsServiceTest {

    @Mock private ListenerStatsRepository statsRepo;
    @Mock private CatalogQueryApi catalog;
    @Mock private ChartRepository chartRepository;
    @Mock private JdbcTemplate jdbc;

    @InjectMocks private ListenerStatsService service;

    @Test
    void getHistory_rule13_includesPlaysUnder15s() {
        // Rule 13: History gồm TẤT CẢ plays, không lọc second_listened
        int userId = 1;
        LocalDateTime from = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 12, 31, 23, 59);

        when(statsRepo.countHistory(userId, from, to)).thenReturn(2L);
        when(statsRepo.findHistory(userId, from, to, 0, 20)).thenReturn(List.of(
            Map.of("play_id", 1L, "song_id", 10, "second_listened", 14, "started_time", LocalDateTime.of(2026, 12, 15, 10, 0)),
            Map.of("play_id", 2L, "song_id", 11, "second_listened", 20, "started_time", LocalDateTime.of(2026, 12, 16, 11, 0))
        ));

        SongSummary song1 = mockSong(10, "Song A");
        SongSummary song2 = mockSong(11, "Song B");
        when(catalog.findSongs(List.of(10, 11))).thenReturn(Map.of(10, song1, 11, song2));

        PageResponse<PlayHistoryItem> result = service.getHistory(userId,
            "2026-12-01T00:00:00", "2026-12-31T23:59:00", 0, 20);

        assertEquals(2, result.items().size());
        assertFalse(result.items().get(0).isStream(), "14s không phải stream");
        assertTrue(result.items().get(1).isStream(), "20s là stream");
    }

    @Test
    void getSummary_rule13_onlyCountsStreams() {
        // Rule 13: Summary chỉ tính stream >= 15s
        int userId = 1;
        when(statsRepo.countStreamsAndListeningTime(eq(userId), any(), any()))
            .thenReturn(Map.of("total_streams", 5L, "total_listening_sec", 100L));
        when(statsRepo.findTopSongs(eq(userId), any(), any(), eq(5))).thenReturn(List.of());
        when(statsRepo.findTopArtists(eq(userId), any(), any(), eq(5))).thenReturn(List.of());
        when(statsRepo.findTopGenres(eq(userId), any(), any(), eq(5))).thenReturn(List.of());
        when(statsRepo.findListenerChartRank(eq(userId), anyString(), any())).thenReturn(null);

        ListenerSummary summary = service.getSummary(userId, "last_7_days");

        assertEquals(5L, summary.totalStreams());
        assertEquals(100L, summary.totalListeningSec());
    }

    private SongSummary mockSong(int id, String title) {
        return new SongSummary(id, title, 30, null, "http://test/audio.mp3",
            null, List.of(), LocalDateTime.now());
    }
}
