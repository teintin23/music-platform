package com.musicplatform.chart.controller;

import com.musicplatform.chart.dto.ChartLatestResponse;
import com.musicplatform.chart.dto.ChartResponse;
import com.musicplatform.chart.service.ChartQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/charts")
@RequiredArgsConstructor
public class ChartController {

    private final ChartQueryService chartQueryService;

    @GetMapping("/latest")
    public ChartLatestResponse latest() {
        return chartQueryService.getLatest();
    }

    @GetMapping("/{type}")
    public ChartResponse chart(
        @PathVariable String type,
        @RequestParam(name = "period", defaultValue = "last_7_days") String period
    ) {
        return chartQueryService.getChart(type, period);
    }
}
