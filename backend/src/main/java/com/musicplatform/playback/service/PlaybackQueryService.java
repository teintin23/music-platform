package com.musicplatform.playback.service;

import com.musicplatform.playback.api.PlaybackQueryApi;
import com.musicplatform.playback.repository.PlayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlaybackQueryService implements PlaybackQueryApi {
    private final PlayRepository playRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<Integer, Long> countStreams(Collection<Integer> songIds) {
        if (songIds == null || songIds.isEmpty()) {
            return Map.of();
        }
        return playRepository.countStreamsBySongIds(songIds);
    }
}