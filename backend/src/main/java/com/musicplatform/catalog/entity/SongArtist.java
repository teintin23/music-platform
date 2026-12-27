package com.musicplatform.catalog.entity;

/** Credit của một artist trên một bài: đúng 1 main, còn lại featured (Rule 8, 9). */
public record SongArtist(int songId, int artistId, String artistName, String creditRole) {

    public static final String MAIN = "main";
    public static final String FEATURED = "featured";
}
