package com.musicplatform.auth.dto;

import com.musicplatform.user.dto.MeResponse;

import java.time.LocalDateTime;

/** Contract: docs/api/auth.md. */
public record AuthResponse(String token, LocalDateTime expiresAt, MeResponse user) {
}
