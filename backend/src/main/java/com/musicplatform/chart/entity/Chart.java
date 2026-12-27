package com.musicplatform.chart.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "chart", uniqueConstraints = @UniqueConstraint(
    columnNames = {"chart_type", "period", "generated_time"}
))
@Getter @Setter @NoArgsConstructor
public class Chart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chart_id")
    private Integer id;

    @Column(name = "chart_type", nullable = false, length = 10)
    private String chartType; // "song" | "artist" | "listener"

    @Column(name = "period", nullable = false, length = 15)
    private String period; // "last_7_days" | "current_month" | "all_time"

    @Column(name = "generated_time", nullable = false)
    private LocalDateTime generatedTime;
}
