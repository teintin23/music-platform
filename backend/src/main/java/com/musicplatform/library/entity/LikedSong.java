package com.musicplatform.library.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Một dòng của bảng liked_song (Rule 17: tách biệt playlist). */
@Getter
@Setter
@NoArgsConstructor
public class LikedSong {

    private Integer userId;
    private Integer songId;
    private LocalDateTime likedTime;
}
