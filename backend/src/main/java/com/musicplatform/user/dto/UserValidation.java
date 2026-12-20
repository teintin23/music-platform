package com.musicplatform.user.dto;

/** Quy tắc validate tài khoản dùng chung cho auth và user. */
public final class UserValidation {

    public static final String USERNAME_REGEX = "^[a-zA-Z0-9_.]{3,50}$";
    public static final String USERNAME_MESSAGE = "must be 3-50 characters: letters, digits, '_' or '.'";
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 72; // giới hạn của BCrypt

    private UserValidation() {
    }
}
