package com.musicplatform.chart.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ChartResponse(
    int chartId,
    String type,
    String period,
    LocalDateTime generatedTime,
    List<ChartEntry> entries
) {}
