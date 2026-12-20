package com.musicplatform.library.dto;

import com.musicplatform.user.api.dto.UserSummary;

import java.time.LocalDateTime;
import java.util.List;

/** PlaylistSummary + songs (sắp theo position, chỉ bài đang hiện). */
public record PlaylistDetail(int id, String name, boolean isPublic, int songCount, String coverUrl,
                             LocalDateTime createdTime, UserSummary owner, List<PlaylistSongItem> songs) {
}
