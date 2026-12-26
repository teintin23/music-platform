package com.musicplatform.playback.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.playback.dto.RecordPlayRequest;
import com.musicplatform.playback.repository.PlayRepository;
import com.musicplatform.security.CurrentUser;
import com.musicplatform.security.CurrentUserProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaybackServiceTest {

    @Mock private PlayRepository playRepository;
    @Mock private CatalogQueryApi catalogQueryApi;
    @Mock private CurrentUserProvider currentUserProvider;

    @InjectMocks private PlaybackService playbackService;

    @Test
    void recordPlay_rule13_secondListened15_returnsIsStreamTrue() {
        when(currentUserProvider.require()).thenReturn(new CurrentUser(1, "test", "listener"));
        when(catalogQueryApi.findDurationSec(1)).thenReturn(Optional.of(30));

        RecordPlayRequest req = new RecordPlayRequest(1, "2026-12-14T10:00:00", 15);
        var res = playbackService.recordPlay(req);

        assertTrue(res.isStream(), "Rule 13: 15s phải được tính là stream");
        verify(playRepository).insertIgnoringDuplicate(1, 1, LocalDateTime.of(2026, 12, 14, 10, 0), 15);
    }

    @Test
    void recordPlay_rule13_secondListened14_returnsIsStreamFalse() {
        when(currentUserProvider.require()).thenReturn(new CurrentUser(1, "test", "listener"));
        when(catalogQueryApi.findDurationSec(1)).thenReturn(Optional.of(30));

        RecordPlayRequest req = new RecordPlayRequest(1, "2026-12-14T10:00:00", 14);
        var res = playbackService.recordPlay(req);

        assertFalse(res.isStream(), "Rule 13: 14s không được tính là stream");
    }

    @Test
    void recordPlay_rule12_exceedsDuration_throws400() {
        when(currentUserProvider.require()).thenReturn(new CurrentUser(1, "test", "listener"));
        when(catalogQueryApi.findDurationSec(1)).thenReturn(Optional.of(20));

        RecordPlayRequest req = new RecordPlayRequest(1, "2026-12-14T10:00:00", 25); // > 20s duration
        ApiException ex = assertThrows(ApiException.class, () -> playbackService.recordPlay(req));
        assertEquals(ErrorCode.INVALID_PLAY, ex.getCode(), "Rule 12: secondListened > duration phải bị từ chối");
    }

    @Test
    void recordPlay_rule28_removedSong_throws404() {
        when(currentUserProvider.require()).thenReturn(new CurrentUser(1, "test", "listener"));
        when(catalogQueryApi.findDurationSec(1)).thenReturn(Optional.empty()); // Bài đã bị gỡ

        RecordPlayRequest req = new RecordPlayRequest(1, "2026-12-14T10:00:00", 15);
        ApiException ex = assertThrows(ApiException.class, () -> playbackService.recordPlay(req));
        assertEquals(ErrorCode.NOT_FOUND, ex.getCode(), "Rule 28: Bài đã gỡ phải trả về 404");
    }

    @Test
    void recordPlay_rule14_multiplePlays_allowed() {
        when(currentUserProvider.require()).thenReturn(new CurrentUser(1, "test", "listener"));
        when(catalogQueryApi.findDurationSec(1)).thenReturn(Optional.of(30));

        // Gọi 2 lần liên tiếp cho cùng 1 bài hát
        playbackService.recordPlay(new RecordPlayRequest(1, "2026-12-14T10:00:00", 20));
        playbackService.recordPlay(new RecordPlayRequest(1, "2026-12-14T10:05:00", 25));

        // Rule 14: mỗi lần nghe tạo một dòng, phân biệt bằng started_time
        verify(playRepository).insertIgnoringDuplicate(1, 1, LocalDateTime.of(2026, 12, 14, 10, 0), 20);
        verify(playRepository).insertIgnoringDuplicate(1, 1, LocalDateTime.of(2026, 12, 14, 10, 5), 25);
    }
}