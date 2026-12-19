package com.musicplatform.chart.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "chart_listener")
@IdClass(ChartListenerId.class)
@Getter @Setter @NoArgsConstructor
public class ChartListener {
    @Id
    @Column(name = "chart_id")
    private Integer chartId;

    @Id
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "chart_rank", nullable = false)
    private Integer chartRank;

    @Column(name = "total_stream", nullable = false)
    private Integer totalStream;

    @Column(name = "total_listening_time", nullable = false)
    private Integer totalListeningTime;

    @Column(name = "reached_time", nullable = false)
    private LocalDateTime reachedTime;

    @Column(name = "previous_rank")
    private Integer previousRank;
}
