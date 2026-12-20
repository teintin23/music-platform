package com.musicplatform.playback.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.playback.dto.RecordPlayRequest;
import com.musicplatform.playback.dto.RecordPlayResponse;
import com.musicplatform.playback.entity.Play;
import com.musicplatform.playback.repository.PlayRepository;
import com.musicplatform.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PlaybackService {
    private final PlayRepository playRepository;
    private final CatalogQueryApi catalogQueryApi;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public RecordPlayResponse recordPlay(RecordPlayRequest request) {
        int userId = currentUserProvider.require().id();
        
        // Rule 28: Kiểm tra bài hát tồn tại và chưa bị gỡ (findDurationSec trả empty nếu đã gỡ)
        Integer durationSec = catalogQueryApi.findDurationSec(request.songId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Song not found or removed"));

        // Rule 12: Validate secondListened (0 <= x <= min(30, duration))
        if (request.secondListened() < 0 || request.secondListened() > 30 || request.secondListened() > durationSec) {
            throw new ApiException(ErrorCode.INVALID_PLAY, "secondListened must be between 0 and min(30, duration)");
        }

        LocalDateTime startedTime = LocalDateTime.parse(request.startedTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        if (startedTime != null) {
            LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
            if (startedTime.isAfter(now.plusMinutes(1))) {
                throw new ApiException(ErrorCode.INVALID_PLAY, "startedTime cannot be more than 1 minute in the future");
            }
        }

        Play play = new Play();
        play.setUserId(userId);
        play.setSongId(request.songId());
        play.setStartedTime(startedTime);
        play.setSecondListened(request.secondListened());

        Play saved = playRepository.save(play);
        
        // Rule 13: isStream = true nếu nghe >= 15 giây
        boolean isStream = request.secondListened() >= 15;

        return new RecordPlayResponse(saved.getId(), isStream);
    }
}