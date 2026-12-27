package com.musicplatform.catalog.entity;

/** Genre của một bài. Mỗi bài có ít nhất 1 genre (Rule 5). */
public record SongGenre(int songId, int genreId, String genreName) {
}
