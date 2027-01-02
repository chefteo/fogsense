
package com.fogsense.registry.dto;

import com.fogsense.registry.entity.DiscoveredDevice;

import java.time.Instant;
import java.util.Map;

public record DiscoveredDeviceResponse(

    String deviceId,
    String bootId,
    String endpoint,
    Map<String, Object> info,
    Instant firstSeen,
    Instant lastSeen
) {

    public static DiscoveredDeviceResponse from(
            DiscoveredDevice device) {

        return new DiscoveredDeviceResponse(
            device.getDeviceId(),
            device.getBootId(),
            device.getEndpoint(),
            device.getInfo(),
            device.getFirstSeen(),
            device.getLastSeen()
        );
    }
}
