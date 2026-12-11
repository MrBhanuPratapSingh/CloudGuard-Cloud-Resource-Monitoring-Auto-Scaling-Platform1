
package com.cloudguard.monitoring.monitor;

import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class DiskMonitor {

    private final FileSystem fileSystem;

    public DiskMonitor() {
        SystemInfo systemInfo = new SystemInfo();
        this.fileSystem =
                systemInfo.getOperatingSystem().getFileSystem();
    }

    public List<Map<String, Object>> getDiskUsage() {

        List<Map<String, Object>> diskDetails = new ArrayList<>();

        for (OSFileStore store : fileSystem.getFileStores()) {

            long totalSpace = store.getTotalSpace();
            long usableSpace = store.getUsableSpace();

            long usedSpace = totalSpace - usableSpace;

            double usagePercentage = 0.0;

            if (totalSpace > 0) {
                usagePercentage =
                        ((double) usedSpace / totalSpace) * 100;
            }

            diskDetails.add(Map.of(
                    "name", store.getName(),
                    "mount", store.getMount(),
                    "totalSpace", totalSpace,
                    "usedSpace", usedSpace,
                    "freeSpace", usableSpace,
                    "usagePercentage",
                    Math.round(usagePercentage * 100.0) / 100.0,
                    "unit", "bytes"
            ));
        }

        return diskDetails;
    }
}
