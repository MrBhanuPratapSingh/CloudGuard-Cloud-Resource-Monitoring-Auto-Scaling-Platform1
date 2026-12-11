
package com.cloudguard.monitoring.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "aggregated_metric_records")
public class AggregatedMetricRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String metricType;

    private String resourceName;

    private Double averageValue;

    private Double minimumValue;

    private Double maximumValue;

    private String unit;

    private LocalDateTime periodStart;

    private LocalDateTime periodEnd;

    public AggregatedMetricRecord() {
    }

    public AggregatedMetricRecord(
            String metricType,
            String resourceName,
            Double averageValue,
            Double minimumValue,
            Double maximumValue,
            String unit,
            LocalDateTime periodStart,
            LocalDateTime periodEnd) {

        this.metricType = metricType;
        this.resourceName = resourceName;
        this.averageValue = averageValue;
        this.minimumValue = minimumValue;
        this.maximumValue = maximumValue;
        this.unit = unit;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
    }

    public Long getId() {
        return id;
    }

    public String getMetricType() {
        return metricType;
    }

    public String getResourceName() {
        return resourceName;
    }

    public Double getAverageValue() {
        return averageValue;
    }

    public Double getMinimumValue() {
        return minimumValue;
    }

    public Double getMaximumValue() {
        return maximumValue;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDateTime getPeriodStart() {
        return periodStart;
    }

    public LocalDateTime getPeriodEnd() {
        return periodEnd;
    }
}
