package com.musicplatform.stats.dto;

import com.musicplatform.user.api.dto.UserSummary;

public record FollowerItem(
    UserSummary user,
    String followedTime
) {}
