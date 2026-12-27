package com.musicplatform.catalog.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Một dòng của bảng album. Thuộc đúng 1 artist, là người tạo (Rule 7). */
@Getter @Setter @NoArgsConstructor
public class Album {

    private Integer id;
    /** Chỉ có khi đọc qua AlbumRepository; null khi album đi kèm một Song. */
    private Artist artist;
    private String title;
    private String coverKey;
    private Integer removedBy;
}
