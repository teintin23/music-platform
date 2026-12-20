package com.musicplatform.library.dto;

import com.musicplatform.user.api.dto.UserSummary;

import java.time.LocalDateTime;

/** songCount / coverUrl chỉ tính bài đang hiện (bỏ bài bị gỡ, Rule 28). coverUrl = ảnh bài đầu tiên. */
public record PlaylistSummary(int id, String name, boolean isPublic, int songCount, String coverUrl,
                              LocalDateTime createdTime, UserSummary owner) {
}
