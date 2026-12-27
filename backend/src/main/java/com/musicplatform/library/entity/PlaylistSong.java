package com.musicplatform.library.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Một dòng của bảng playlist_song. PK (playlist_id, song_id) = Rule 16; position 1..n,
 * unique (playlist_id, position) DEFERRABLE nên đổi thứ tự được trong 1 transaction.
 */
@Getter
@Setter
@NoArgsConstructor
public class PlaylistSong {

    private Integer playlistId;
    /** song thuộc catalog → chỉ giữ id. */
    private Integer songId;
    private LocalDateTime addedTime;
    private Integer position;
}
