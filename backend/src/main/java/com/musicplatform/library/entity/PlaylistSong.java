package com.musicplatform.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Bảng playlist_song. PK (playlist_id, song_id) = Rule 16; position 1..n,
 * unique (playlist_id, position) DEFERRABLE nên đổi thứ tự được trong 1 transaction.
 */
@Entity
@Table(name = "playlist_song")
@IdClass(PlaylistSongId.class)
@Getter
@Setter
@NoArgsConstructor
public class PlaylistSong {

    @Id
    @Column(name = "playlist_id")
    private Integer playlistId;

    /** song thuộc catalog → chỉ giữ id. */
    @Id
    @Column(name = "song_id")
    private Integer songId;

    @Column(name = "added_time", nullable = false)
    private LocalDateTime addedTime;

    @Column(nullable = false)
    private Integer position;
}
