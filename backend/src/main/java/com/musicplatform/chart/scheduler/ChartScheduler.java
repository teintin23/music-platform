package com.musicplatform.chart.scheduler;

import com.musicplatform.chart.config.ChartProperties;
import com.musicplatform.chart.service.ChartBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ChartScheduler {
    private final ChartBuilder chartBuilder;
    private final ChartProperties chartProperties;

    /**
     * Run daily at 00:00 Asia/Ho_Chi_Minh (Rule 21).
     */
    @Scheduled(cron = "${app.chart.cron}", zone = "${app.chart.zone}")
    public void scheduledChartBuild() {
        log.info("Scheduled chart build started");
        try {
            chartBuilder.buildAllCharts();
        } catch (Exception e) {
            log.error("Scheduled chart build failed", e);
        }
    }

    /**
     * On startup, build charts if today's charts don't exist.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        log.info("Checking if charts need to be built on startup");
        try {
            chartBuilder.buildAllCharts();
        } catch (Exception e) {
            log.error("Startup chart build failed", e);
        }
    }
}
