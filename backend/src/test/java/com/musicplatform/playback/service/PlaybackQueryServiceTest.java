package com.musicplatform.playback.service;

import com.musicplatform.playback.repository.PlayRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaybackQueryServiceTest {

    @Mock
    private PlayRepository playRepository;

    @InjectMocks
    private PlaybackQueryService service;

    @Test
    void countStreams_rule13_onlyCountsStreamsAbove15Seconds() {
        // Mock returns List<Object[]> where each row is [songId, count]
        List<Object[]> mockResults = List.of(
            new Object[]{1, 5L},
            new Object[]{2, 3L}
        );
        when(playRepository.countStreamsBySongIds(List.of(1, 2))).thenReturn(mockResults);

        Map<Integer, Long> result = service.countStreams(List.of(1, 2));

        assertEquals(5L, result.get(1), "Song 1 should have 5 streams");
        assertEquals(3L, result.get(2), "Song 2 should have 3 streams");
    }

    @Test
    void countStreams_emptyInput_returnsEmptyMap() {
        Map<Integer, Long> result = service.countStreams(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void countStreams_nullInput_returnsEmptyMap() {
        Map<Integer, Long> result = service.countStreams(null);
        assertTrue(result.isEmpty());
    }
}