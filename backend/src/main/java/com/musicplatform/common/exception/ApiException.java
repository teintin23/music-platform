package com.musicplatform.common.exception;

public class ApiException extends RuntimeException {
    private final ErrorCode code;

    public ApiException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ApiException(ErrorCode code) {
        this(code, null);
    }

    public ErrorCode getCode() {
        return code;
    }
}