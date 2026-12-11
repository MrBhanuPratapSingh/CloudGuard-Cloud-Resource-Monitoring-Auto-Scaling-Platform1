
package com.cloudguard.monitoring.service;

import com.cloudguard.monitoring.entity.MetricRecord;
import com.cloudguard.monitoring.entity.AggregatedMetricRecord;
import com.cloudguard.monitoring.repository.MetricRepository;
import com.cloudguard.monitoring.repository.AggregatedMetricRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.DoubleSummaryStatistics;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MetricService {

    private final MetricRepository metricRepository;
    private final AggregatedMetricRepository aggregatedMetricRepository;

    public MetricService(
            MetricRepository metricRepository,
            AggregatedMetricRepository aggregatedMetricRepository) {

        this.metricRepository = metricRepository;
        this.aggregatedMetricRepository = aggregatedMetricRepository;
    }

    public MetricRecord saveMetric(
            String metricType,
            String resourceName,
            Double metricValue,
            String unit) {

        MetricRecord metric = new MetricRecord(
                metricType,
                resourceName,
                metricValue,
                unit,
                LocalDateTime.now()
        );

        return metricRepository.save(metric);
    }

    public List<MetricRecord> getAllMetrics() {
        return metricRepository.findAll();
    }

    public void aggregateMetrics(
            LocalDateTime start,
            LocalDateTime end) {

        List<MetricRecord> records =
        		metricRepository
        	    .findByCollectedAtGreaterThanEqualAndCollectedAtLessThan(start, end);

        Map<String, List<MetricRecord>> groupedRecords =
                records.stream().collect(
                        Collectors.groupingBy(
                                record -> record.getMetricType()
                                        + "_" + record.getResourceName()
                                        + "_" + record.getUnit()
                        )
                );

        for (List<MetricRecord> group : groupedRecords.values()) {

            DoubleSummaryStatistics statistics =
                    group.stream()
                            .mapToDouble(MetricRecord::getMetricValue)
                            .summaryStatistics();

            MetricRecord firstRecord = group.get(0);

            AggregatedMetricRecord aggregated =
                    new AggregatedMetricRecord(
                            firstRecord.getMetricType(),
                            firstRecord.getResourceName(),
                            statistics.getAverage(),
                            statistics.getMin(),
                            statistics.getMax(),
                            firstRecord.getUnit(),
                            start,
                            end
                    );

            boolean alreadyExists =
                    aggregatedMetricRepository
                            .existsByMetricTypeAndResourceNameAndUnitAndPeriodStartAndPeriodEnd(
                                    firstRecord.getMetricType(),
                                    firstRecord.getResourceName(),
                                    firstRecord.getUnit(),
                                    start,
                                    end
                            );

            if (!alreadyExists) {
                aggregatedMetricRepository.save(aggregated);
                System.out.println("Aggregated metric saved: "
                        + firstRecord.getMetricType()
                        + " - " + firstRecord.getResourceName());
            } else {
                System.out.println("Duplicate aggregation skipped: "
                        + firstRecord.getMetricType()
                        + " - " + firstRecord.getResourceName());
            }
        }
    }
}
