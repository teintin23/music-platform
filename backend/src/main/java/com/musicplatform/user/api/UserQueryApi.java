package com.musicplatform.user.api;

import com.musicplatform.user.api.dto.UserSummary;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/** Owner: [Hoàng Anh]. Module khác lấy thông tin user qua đây. Contract: docs/api/README.md §3. */
public interface UserQueryApi {

    Optional<UserSummary> findById(int userId);

    /** Key = userId; id không tồn tại thì không có trong map. */
    Map<Integer, UserSummary> findByIds(Collection<Integer> userIds);
}
