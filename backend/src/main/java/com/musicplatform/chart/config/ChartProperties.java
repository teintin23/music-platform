package com.musicplatform.chart.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.chart")
public class ChartProperties {
    private String cron = "0 0 0 * * *"; // Default: 00:00 every day
    private String zone = "Asia/Ho_Chi_Minh";

    public String getCron() {
        return cron;
    }

    public void setCron(String cron) {
        this.cron = cron;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }
}