package com.musicplatform.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Mã lỗi nghiệp vụ trả về trong ErrorResponse.code. [SHARED]
 * Thêm mã mới = PR shared: (1 dòng ở đây + 1 dòng trong docs/api/README.md §2).
 */
public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Request is invalid"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "You do not have permission to do this"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    USERNAME_TAKEN(HttpStatus.CONFLICT, "Username is already taken"),
    EMAIL_TAKEN(HttpStatus.CONFLICT, "Email is already taken"),
    BAD_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Wrong username/email or password"),
    ALREADY_ARTIST(HttpStatus.CONFLICT, "This account already has an artist profile"),
    ADMIN_CANNOT_BE_ARTIST(HttpStatus.FORBIDDEN, "Admin accounts cannot have an artist profile"),
    NOT_AN_ARTIST(HttpStatus.FORBIDDEN, "An artist profile is required"),
    INVALID_AUDIO(HttpStatus.BAD_REQUEST, "File must be an MP3"),
    DURATION_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "Song duration must be between 15 and 30 seconds"),
    GENRE_REQUIRED(HttpStatus.BAD_REQUEST, "A song must have at least one genre"),
    GENRE_IN_USE(HttpStatus.CONFLICT, "Genre is still used by songs"),
    GENRE_NAME_TAKEN(HttpStatus.CONFLICT, "Genre name already exists"),
    SONG_ALREADY_IN_PLAYLIST(HttpStatus.CONFLICT, "Song is already in this playlist"),
    INVALID_PLAYLIST_ORDER(HttpStatus.BAD_REQUEST, "Song order must contain exactly the songs of the playlist"),
    INVALID_PLAY(HttpStatus.BAD_REQUEST, "Invalid play data"),
    STORAGE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "File storage error"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus status() {
        return status;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
