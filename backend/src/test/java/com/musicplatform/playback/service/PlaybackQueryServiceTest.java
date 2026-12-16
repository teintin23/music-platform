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

    @Mock private PlayRepository playRepository;
    @InjectMocks private PlaybackQueryService playbackQueryService;

    @Test
    void countStreams_onlyCountsStreams() {
        List<Integer> songIds = List.of(1, 2);
        Map<Integer, Long> expected = Map.of(1, 5L, 2, 3L);
        when(playRepository.countStreamsBySongIds(songIds)).thenReturn(expected);

        Map<Integer, Long> result = playbackQueryService.countStreams(songIds);
        assertEquals(expected, result);
    }

    @Test
    void countStreams_emptyCollection_returnsEmptyMap() {
        Map<Integer, Long> result = playbackQueryService.countStreams(List.of());
        assertTrue(result.isEmpty());
        verify(playRepository, never()).countStreamsBySongIds(any());
    }
}