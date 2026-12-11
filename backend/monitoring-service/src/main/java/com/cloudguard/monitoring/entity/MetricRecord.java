
package com.cloudguard.monitoring.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "metric_records")
public class MetricRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String metricType;

    private String resourceName;

    private Double metricValue;

    private String unit;

    private LocalDateTime collectedAt;

    public MetricRecord() {
    }

    public MetricRecord(
            String metricType,
            String resourceName,
            Double metricValue,
            String unit,
            LocalDateTime collectedAt) {

        this.metricType = metricType;
        this.resourceName = resourceName;
        this.metricValue = metricValue;
        this.unit = unit;
        this.collectedAt = collectedAt;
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

    public Double getMetricValue() {
        return metricValue;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDateTime getCollectedAt() {
        return collectedAt;
    }
}
