package com.musicplatform.user.service;

import com.musicplatform.user.api.UserQueryApi;
import com.musicplatform.user.api.dto.UserSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserQueryService implements UserQueryApi {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<UserSummary> USER_SUMMARY_ROW_MAPPER = (rs, rowNum) ->
        new UserSummary(
            rs.getInt("user_id"),
            rs.getString("username")
        );

    public UserQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<UserSummary> findById(int userId) {
        List<UserSummary> users = jdbcTemplate.query(
            "SELECT user_id, username FROM app_user WHERE user_id = ?",
            USER_SUMMARY_ROW_MAPPER,
            userId
        );

        return users.stream().findFirst();
    }

    @Override
    public Map<Integer, UserSummary> findByIds(Collection<Integer> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }

        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(userIds));
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));

        String sql = """
            SELECT user_id, username
            FROM app_user
            WHERE user_id IN (%s)
            """.formatted(placeholders);

        List<UserSummary> users = jdbcTemplate.query(sql, USER_SUMMARY_ROW_MAPPER, ids.toArray());

        return users.stream()
            .collect(Collectors.toMap(
                UserSummary::id,
                Function.identity()
            ));
    }
}
