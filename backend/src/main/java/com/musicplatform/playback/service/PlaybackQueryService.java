package com.musicplatform.playback.service;

import com.musicplatform.playback.api.PlaybackQueryApi;
import com.musicplatform.playback.repository.PlayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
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
        
        // Repository returns List<Object[]> where each row is [songId, count]
        List<Object[]> results = playRepository.countStreamsBySongIds(songIds);
        
        // Convert to Map<Integer, Long>
        Map<Integer, Long> streamCounts = new HashMap<>();
        for (Object[] row : results) {
            Integer songId = ((Number) row[0]).intValue();
            Long count = ((Number) row[1]).longValue();
            streamCounts.put(songId, count);
        }
        
        return streamCounts;
    }
}