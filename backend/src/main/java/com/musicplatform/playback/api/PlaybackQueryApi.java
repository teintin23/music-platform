package com.musicplatform.playback.api;

import java.util.Collection;
import java.util.Map;

/**
 * Cross-module API for playback statistics.
 * Other modules (e.g. catalog/studio) call this to display stream counts.
 * Contract: docs/api/README.md §3
 * Owner: Tuan Anh
 */
public interface PlaybackQueryApi {
    /**
     * Count streams (plays with second_listened >= 15, Rule 13) for the given song ids.
     * Missing ids are omitted from the result (never null values).
     *
     * @param songIds ids to query; empty collection -> empty map
     * @return songId -> stream count
     */
    Map<Integer, Long> countStreams(Collection<Integer> songIds);
}