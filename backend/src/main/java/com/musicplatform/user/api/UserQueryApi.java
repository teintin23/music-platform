package com.musicplatform.user.api;

import com.musicplatform.user.api.dto.UserSummary;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public interface UserQueryApi {

    Optional<UserSummary> findById(int userId);

    Map<Integer, UserSummary> findByIds(Collection<Integer> userIds);
}
