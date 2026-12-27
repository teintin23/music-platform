package com.musicplatform.catalog.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Một dòng của bảng song, kèm album chứa bài. */
@Getter @Setter @NoArgsConstructor
public class Song {

    private Integer id;
    /** null = single (Rule 6). */
    private Album album;
    private String title;
    /** Giây, 15-30. */
    private Integer duration;
    private String fileKey;
    private String coverKey;
    /** DB tự ghi now() lúc insert (Rule 10). */
    private LocalDateTime uploadedTime;
    private Integer removedBy;
}
