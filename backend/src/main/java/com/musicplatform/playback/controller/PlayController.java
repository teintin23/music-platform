package com.musicplatform.playback.controller;

import com.musicplatform.playback.dto.RecordPlayRequest;
import com.musicplatform.playback.dto.RecordPlayResponse;
import com.musicplatform.playback.service.PlaybackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plays")
@RequiredArgsConstructor
public class PlayController {
    private final PlaybackService playbackService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecordPlayResponse recordPlay(@Valid @RequestBody RecordPlayRequest request) {
        return playbackService.recordPlay(request);
    }
}