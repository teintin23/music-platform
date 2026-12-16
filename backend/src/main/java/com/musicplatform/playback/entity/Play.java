package com.musicplatform.playback.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "play")
@Getter @Setter @NoArgsConstructor
public class Play {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "play_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "song_id", nullable = false)
    private Integer songId;

    @Column(name = "started_time", nullable = false)
    private LocalDateTime startedTime;

    @Column(name = "second_listened", nullable = false)
    private Integer secondListened;
}