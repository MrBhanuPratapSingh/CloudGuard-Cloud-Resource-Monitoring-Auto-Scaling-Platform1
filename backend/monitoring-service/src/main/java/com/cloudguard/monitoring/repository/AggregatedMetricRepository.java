
package com.cloudguard.monitoring.repository;

import com.cloudguard.monitoring.entity.AggregatedMetricRecord;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AggregatedMetricRepository
        extends JpaRepository<AggregatedMetricRecord, Long> {
	boolean existsByMetricTypeAndResourceNameAndUnitAndPeriodStartAndPeriodEnd(
	        String metricType,
	        String resourceName,
	        String unit,
	        LocalDateTime periodStart,
	        LocalDateTime periodEnd
	);

}
