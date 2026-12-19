package com.musicplatform.chart.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "chart_song")
@IdClass(ChartSongId.class)
@Getter @Setter @NoArgsConstructor
public class ChartSong {
    @Id
    @Column(name = "chart_id")
    private Integer chartId;

    @Id
    @Column(name = "song_id")
    private Integer songId;

    @Column(name = "chart_rank", nullable = false)
    private Integer chartRank; // 1-10

    @Column(name = "total_stream", nullable = false)
    private Integer totalStream;

    @Column(name = "distinct_listener", nullable = false)
    private Integer distinctListener;

    @Column(name = "total_listening_time", nullable = false)
    private Integer totalListeningTime;

    @Column(name = "reached_time", nullable = false)
    private LocalDateTime reachedTime;

    @Column(name = "previous_rank")
    private Integer previousRank; // null = new entry
}
