package com.musicplatform.library.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Một dòng của bảng playlist. Rule 15: đúng 1 user sở hữu, public hoặc private. */
@Getter
@Setter
@NoArgsConstructor
public class Playlist {

    private Integer playlistId;
    /** app_user thuộc module user → chỉ giữ id. */
    private Integer userId;
    private String name;
    /** Cột is_public. */
    private boolean publicPlaylist;
    private LocalDateTime createdTime;
}
