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

/** Bảng liked_song (Rule 17: tách biệt playlist). */
@Entity
@Table(name = "liked_song")
@IdClass(LikedSongId.class)
@Getter
@Setter
@NoArgsConstructor
public class LikedSong {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @Id
    @Column(name = "song_id")
    private Integer songId;

    @Column(name = "liked_time", nullable = false)
    private LocalDateTime likedTime;
}
