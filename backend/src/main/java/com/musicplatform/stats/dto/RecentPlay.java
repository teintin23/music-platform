package com.musicplatform.stats.dto;

import com.musicplatform.catalog.api.dto.SongSummary;
import com.musicplatform.user.api.dto.UserSummary;

public record RecentPlay(
    long playId,
    String startedTime,
    int secondListened,
    boolean isStream,
    SongSummary song,
    UserSummary user
) {}
