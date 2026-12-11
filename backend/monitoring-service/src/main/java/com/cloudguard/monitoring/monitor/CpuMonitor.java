
package com.cloudguard.monitoring.monitor;

import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

@Component
public class CpuMonitor {

    private final CentralProcessor processor;

    public CpuMonitor() {
        SystemInfo systemInfo = new SystemInfo();
        this.processor = systemInfo.getHardware().getProcessor();
    }

    public double getCpuUsage() {

        long[] previousTicks = processor.getSystemCpuLoadTicks();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                "CPU monitoring was interrupted", e
            );
        }

        double cpuUsage =
                processor.getSystemCpuLoadBetweenTicks(previousTicks) * 100;

        return Math.round(cpuUsage * 100.0) / 100.0;
    }
}
