
package com.cloudguard.monitoring.monitor;

import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.NetworkIF;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class NetworkMonitor {

    private final List<NetworkIF> networkInterfaces;

    public NetworkMonitor() {
        SystemInfo systemInfo = new SystemInfo();

        this.networkInterfaces =
                systemInfo.getHardware().getNetworkIFs();
    }

    public List<Map<String, Object>> getNetworkUsage() {

        List<Map<String, Object>> networkDetails =
                new ArrayList<>();

        for (NetworkIF network : networkInterfaces) {

            network.updateAttributes();

            networkDetails.add(Map.of(
                    "name", network.getName(),
                    "displayName", network.getDisplayName(),
                    "bytesReceived", network.getBytesRecv(),
                    "bytesSent", network.getBytesSent(),
                    "packetsReceived", network.getPacketsRecv(),
                    "packetsSent", network.getPacketsSent(),
                    "unit", "bytes"
            ));
        }

        return networkDetails;
    }
}
