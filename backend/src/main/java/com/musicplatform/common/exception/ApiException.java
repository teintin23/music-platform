package com.musicplatform.common.exception;

/** Ném từ service khi vi phạm business rule; GlobalExceptionHandler chuyển thành ErrorResponse. [SHARED] */
public class ApiException extends RuntimeException {

    private final ErrorCode code;

    public ApiException(ErrorCode code) {
        this(code, code.defaultMessage());
    }

    public ApiException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode code() {
        return code;
    }

    /** Tên kiểu getter, giữ cho code đã viết theo bản tạm của S1-TA-01 (PlaybackServiceTest). */
    public ErrorCode getCode() {
        return code;
    }
}
