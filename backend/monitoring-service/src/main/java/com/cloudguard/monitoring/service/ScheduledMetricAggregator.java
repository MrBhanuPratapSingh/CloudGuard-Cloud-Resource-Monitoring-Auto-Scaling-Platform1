
package com.cloudguard.monitoring.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ScheduledMetricAggregator {

    private final MetricService metricService;

    public ScheduledMetricAggregator(MetricService metricService) {
        this.metricService = metricService;
    }

    @Scheduled(cron = "0 0 * * * *", zone = "Asia/Kolkata")
    public void aggregateHourlyMetrics() {

        LocalDateTime end = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        LocalDateTime start = end.minusHours(1);

        System.out.println("Starting hourly metric aggregation...");
        System.out.println("Start: " + start);
        System.out.println("End: " + end);

        metricService.aggregateMetrics(start, end);

        System.out.println("Hourly metric aggregation completed.");
    }
}
