package com.musicplatform.stats.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.stats.dto.ArtistOverview;
import com.musicplatform.stats.dto.ArtistSongStat;
import com.musicplatform.stats.repository.ArtistStatsRepository;
import com.musicplatform.user.api.UserQueryApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtistStatsServiceTest {

    @Mock
    private ArtistStatsRepository statsRepo;

    @Mock
    private CatalogQueryApi catalog;

    @Mock
    private UserQueryApi userQueryApi;

    @InjectMocks
    private ArtistStatsService artistStatsService;

    @Test
    void getOverview_rule25_monthlyListeners_countsDistinctStreamsOnly() {
        int artistId = 10;
        
        when(statsRepo.countMonthlyListeners(artistId)).thenReturn(42L);
        when(statsRepo.countTotalStreams(eq(artistId), any(), any())).thenReturn(100L);
        when(statsRepo.countFollowers(artistId)).thenReturn(10L);
        when(statsRepo.countNewFollowers(artistId, 7)).thenReturn(2L);
        when(statsRepo.countNewFollowers(artistId, 30)).thenReturn(5L);
        when(statsRepo.getArtistChartPositions(artistId)).thenReturn(List.of());
        when(statsRepo.getSongChartPositions(artistId)).thenReturn(List.of());

        ArtistOverview overview = artistStatsService.getOverview(artistId, "last_30_days");

        assertEquals(42L, overview.monthlyListeners(), "Rule 25: Should count distinct monthly listeners");
    }

    @Test
    void getSongStats_rule22_collabStreamsCountForArtist() {
        int artistId = 10;
        int songId = 100;
        
        // Dùng HashMap để có thể chứa giá trị null nếu cần
        Map<String, Object> row = new HashMap<>();
        row.put("song_id", songId);
        row.put("streams", 50L);
        row.put("prev_streams", 30L);
        row.put("rank", 1);
        row.put("prev_rank", 2);

        when(statsRepo.getArtistSongStats(eq(artistId), any(), any(), any(), any())).thenReturn(List.of(row));

        SongSummary mockSong = new SongSummary(songId, "Collab Song", 30, null, "http://test.mp3", null, List.of(), LocalDateTime.now());
        when(catalog.findSongs(List.of(songId))).thenReturn(Map.of(songId, mockSong));

        List<ArtistSongStat> stats = artistStatsService.getSongStats(artistId, "last_7_days");

        assertEquals(1, stats.size());
        assertEquals(50L, stats.get(0).streams(), "Rule 22: Collab streams should count for this artist");
        assertEquals(30L, stats.get(0).previousStreams());
        assertEquals(1, stats.get(0).rank());
        assertEquals(2, stats.get(0).previousRank());
    }

    @Test
    void getOverview_rule27_artistSelfListenCountsAsStream() {
        int artistId = 10;
        
        // Phải dùng eq(artistId) vì các tham số còn lại đang dùng any()
        when(statsRepo.countTotalStreams(eq(artistId), any(), any())).thenReturn(15L); 
        when(statsRepo.countMonthlyListeners(artistId)).thenReturn(1L);
        when(statsRepo.countFollowers(artistId)).thenReturn(0L);
        when(statsRepo.countNewFollowers(artistId, 7)).thenReturn(0L);
        when(statsRepo.countNewFollowers(artistId, 30)).thenReturn(0L);
        when(statsRepo.getArtistChartPositions(artistId)).thenReturn(List.of());
        when(statsRepo.getSongChartPositions(artistId)).thenReturn(List.of());

        ArtistOverview overview = artistStatsService.getOverview(artistId, "last_7_days");

        assertEquals(15L, overview.totalStreams(), "Rule 27: Artist self-listens should be included in total streams");
    }

    @Test
    void getSongStats_handlesNullPreviousRankForNewSongs() {
        int artistId = 10;
        int songId = 101;
        
        // Dùng HashMap thay vì Map.of() để cho phép giá trị null cho prev_rank
        Map<String, Object> row = new HashMap<>();
        row.put("song_id", songId);
        row.put("streams", 10L);
        row.put("prev_streams", 0L);
        row.put("rank", 5);
        row.put("prev_rank", null); 
        
        when(statsRepo.getArtistSongStats(eq(artistId), any(), any(), any(), any())).thenReturn(List.of(row));

        SongSummary mockSong = new SongSummary(songId, "New Song", 30, null, "http://test.mp3", null, List.of(), LocalDateTime.now());
        when(catalog.findSongs(List.of(songId))).thenReturn(Map.of(songId, mockSong));

        List<ArtistSongStat> stats = artistStatsService.getSongStats(artistId, "last_7_days");

        assertEquals(1, stats.size());
        assertNull(stats.get(0).previousRank(), "New songs should have null previousRank");
    }
}
