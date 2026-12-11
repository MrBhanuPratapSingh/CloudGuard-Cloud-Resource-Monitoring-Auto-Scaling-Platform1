
package com.cloudguard.monitoring.controller;
import java.util.List;

import com.cloudguard.monitoring.monitor.CpuMonitor;
import com.cloudguard.monitoring.monitor.MemoryMonitor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.cloudguard.monitoring.monitor.DiskMonitor;
import com.cloudguard.monitoring.monitor.NetworkMonitor;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class CpuController {

    private final CpuMonitor cpuMonitor;
    private final MemoryMonitor memoryMonitor;
    private final DiskMonitor diskMonitor;
    private final NetworkMonitor networkMonitor;

    public CpuController(
            CpuMonitor cpuMonitor,
            MemoryMonitor memoryMonitor,
            DiskMonitor diskMonitor,
            NetworkMonitor networkMonitor) {

        this.cpuMonitor = cpuMonitor;
        this.memoryMonitor = memoryMonitor;
        this.diskMonitor = diskMonitor;
        this.networkMonitor = networkMonitor;
    }

    @GetMapping("/cpu")
    public Map<String, Object> getCpuUsage() {

        double cpuUsage = cpuMonitor.getCpuUsage();

        return Map.of(
                "cpuUsage", cpuUsage,
                "unit", "%"
        );
    }

    @GetMapping("/memory")
    public Map<String, Object> getMemoryUsage() {

        return memoryMonitor.getMemoryUsage();
    }
    
    @GetMapping("/disk")
    public List<Map<String, Object>> getDiskUsage() {
        return diskMonitor.getDiskUsage();
    }
    
    @GetMapping("/network")
    public List<Map<String, Object>> getNetworkUsage() {
        return networkMonitor.getNetworkUsage();
    }
}
