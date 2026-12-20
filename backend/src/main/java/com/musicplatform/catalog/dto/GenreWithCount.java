package com.musicplatform.catalog.dto;

/** songCount chỉ đếm bài listener nhìn thấy. */
public record GenreWithCount(int id, String name, long songCount) {
}
