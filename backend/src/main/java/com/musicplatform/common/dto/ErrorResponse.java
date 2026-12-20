package com.musicplatform.common.dto;

import com.musicplatform.common.exception.ErrorCode;

import java.time.LocalDateTime;

/** Body lỗi chuẩn của mọi API. [SHARED] Contract: docs/api/README.md §2. */
public record ErrorResponse(int status, String code, String message, LocalDateTime timestamp) {

    public static ErrorResponse of(ErrorCode code, String message) {
        return new ErrorResponse(code.status().value(), code.name(), message, LocalDateTime.now());
    }
}
