package com.musicplatform.user.dto;

import java.time.LocalDateTime;

/** Contract: docs/api/user.md. artistId = id nếu đã có artist profile, ngược lại null. */
public record MeResponse(int id, String username, String email, String role,
                         Integer artistId, LocalDateTime createdTime) {
}
