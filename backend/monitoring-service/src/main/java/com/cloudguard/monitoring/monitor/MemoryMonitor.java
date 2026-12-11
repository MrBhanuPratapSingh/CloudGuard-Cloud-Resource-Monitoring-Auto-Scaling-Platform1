
package com.cloudguard.monitoring.monitor;

import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;

import java.util.HashMap;
import java.util.Map;

@Component
public class MemoryMonitor {

    private final GlobalMemory memory;

    public MemoryMonitor() {
        SystemInfo systemInfo = new SystemInfo();
        this.memory = systemInfo.getHardware().getMemory();
    }

    public Map<String, Object> getMemoryUsage() {

        long totalMemory = memory.getTotal();
        long availableMemory = memory.getAvailable();

        long usedMemory = totalMemory - availableMemory;

        double memoryUsage =
                ((double) usedMemory / totalMemory) * 100;

        Map<String, Object> result = new HashMap<>();

        result.put("totalMemory", totalMemory);
        result.put("availableMemory", availableMemory);
        result.put("usedMemory", usedMemory);
        result.put("memoryUsage",
                Math.round(memoryUsage * 100.0) / 100.0);
        result.put("unit", "bytes");

        return result;
    }
}
