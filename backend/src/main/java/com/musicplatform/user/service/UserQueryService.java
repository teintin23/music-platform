package com.musicplatform.user.service;

import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import com.musicplatform.user.entity.AppUser;
import com.musicplatform.user.repository.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
class UserQueryService implements UserQueryApi {

    private final AppUserRepository users;

    UserQueryService(AppUserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<UserSummary> findById(int userId) {
        return users.findById(userId).map(UserQueryService::toSummary);
    }

    @Override
    public Map<Integer, UserSummary> findByIds(Collection<Integer> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return users.findAllById(userIds).stream()
                .map(UserQueryService::toSummary)
                .collect(Collectors.toMap(UserSummary::id, Function.identity()));
    }

    private static UserSummary toSummary(AppUser u) {
        return new UserSummary(u.getUserId(), u.getUsername());
    }
}
