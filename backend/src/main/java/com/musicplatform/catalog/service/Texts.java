package com.musicplatform.catalog.service;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;

/** Kiểm tên/tiêu đề: bỏ khoảng trắng hai đầu, dài 1..max ký tự. */
final class Texts {

    static final int SONG_TITLE_MAX = 150;
    static final int ALBUM_TITLE_MAX = 150;
    static final int ARTIST_NAME_MAX = 100;
    static final int GENRE_NAME_MAX = 50;

    private Texts() {
    }

    static String require(String value, int max, String field) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty() || text.length() > max) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, field + ": length must be between 1 and " + max);
        }
        return text;
    }
}
