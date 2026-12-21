package com.musicplatform.chart.dto;

import java.time.LocalDateTime;

public record ChartLatestResponse(
    LocalDateTime generatedTime
) {}
