package com.musicplatform.catalog.api.dto;

/** songCount gồm cả bài đã gỡ, vì các bài đó vẫn chặn việc xoá genre (Rule 11). */
public record GenreAdminRow(int id, String name, long songCount) {
}
