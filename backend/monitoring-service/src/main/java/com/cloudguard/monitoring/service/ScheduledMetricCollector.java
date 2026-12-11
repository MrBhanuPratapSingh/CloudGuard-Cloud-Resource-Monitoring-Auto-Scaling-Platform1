
package com.cloudguard.monitoring.service;

import com.cloudguard.monitoring.monitor.CpuMonitor;
import com.cloudguard.monitoring.monitor.MemoryMonitor;
import com.cloudguard.monitoring.monitor.DiskMonitor;
import com.cloudguard.monitoring.monitor.NetworkMonitor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class ScheduledMetricCollector {

    private final CpuMonitor cpuMonitor;
    private final MemoryMonitor memoryMonitor;
    private final DiskMonitor diskMonitor;
    private final NetworkMonitor networkMonitor;
    private final MetricService metricService;

    public ScheduledMetricCollector(
            CpuMonitor cpuMonitor,
            MemoryMonitor memoryMonitor,
            DiskMonitor diskMonitor,
            NetworkMonitor networkMonitor,
            MetricService metricService) {

        this.cpuMonitor = cpuMonitor;
        this.memoryMonitor = memoryMonitor;
        this.diskMonitor = diskMonitor;
        this.networkMonitor = networkMonitor;
        this.metricService = metricService;
    }

    // Collect metrics every 60 seconds
    @Scheduled(fixedRate = 60000)
    public void collectMetrics() {

        System.out.println("Starting scheduled metric collection...");

        // CPU Monitoring
        double cpuUsage = cpuMonitor.getCpuUsage();

        metricService.saveMetric(
                "CPU",
                "Local Machine",
                cpuUsage,
                "%"
        );

        // RAM Monitoring
        Map<String, Object> memory =
                memoryMonitor.getMemoryUsage();

        metricService.saveMetric(
                "MEMORY",
                "Local Machine",
                ((Number) memory.get("memoryUsage")).doubleValue(),
                "%"
        );

        // Disk Monitoring
        List<Map<String, Object>> disks =
                diskMonitor.getDiskUsage();

        for (Map<String, Object> disk : disks) {

            metricService.saveMetric(
                    "DISK",
                    String.valueOf(disk.get("mount")),
                    ((Number) disk.get("usagePercentage")).doubleValue(),
                    "%"
            );
        }

        // Network Monitoring
        List<Map<String, Object>> networks =
                networkMonitor.getNetworkUsage();

        for (Map<String, Object> network : networks) {

            String networkName =
                    String.valueOf(network.get("name"));

            metricService.saveMetric(
                    "NETWORK_RECEIVED",
                    networkName,
                    ((Number) network.get("bytesReceived")).doubleValue(),
                    "bytes"
            );

            metricService.saveMetric(
                    "NETWORK_SENT",
                    networkName,
                    ((Number) network.get("bytesSent")).doubleValue(),
                    "bytes"
            );
        }

        System.out.println("Metric collection completed.");
    }
}
