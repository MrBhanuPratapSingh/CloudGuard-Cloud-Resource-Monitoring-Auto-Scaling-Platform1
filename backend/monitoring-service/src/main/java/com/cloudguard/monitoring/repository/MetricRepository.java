
package com.cloudguard.monitoring.repository;

import com.cloudguard.monitoring.entity.MetricRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MetricRepository
        extends JpaRepository<MetricRecord, Long> {


List<MetricRecord> findByCollectedAtGreaterThanEqualAndCollectedAtLessThan(
        LocalDateTime start,
        LocalDateTime end
);

}
