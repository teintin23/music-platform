package com.musicplatform.playback.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/** Một dòng của quan hệ Plays (Listener nghe Song), khoá (user_id, song_id, started_time). */
@Entity
@Table(name = "play")
@IdClass(PlayId.class)
@Getter @Setter @NoArgsConstructor
public class Play {

    @Id
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Id
    @Column(name = "song_id", nullable = false)
    private Integer songId;

    @Id
    @Column(name = "started_time", nullable = false)
    private LocalDateTime startedTime;

    @Column(name = "second_listened", nullable = false)
    private Integer secondListened;
}
