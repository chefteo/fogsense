
package com.fogsense.registry.dto;

import com.fogsense.registry.entity.Device;

import java.time.Instant;
import java.util.Map;

public record DeviceResponse(

    String deviceId,
    String name,
    String type,
    int version,
    String status,
    Map<String, Object> specification,
    Map<String, Object> state,
    Instant createdAt,
    Instant lastSeen

) {

    public static DeviceResponse from(Device device) {

        return new DeviceResponse(
            device.getDeviceId(),
            device.getName(),
            device.getDeviceType().getType(),
            device.getDeviceType().getVersion(),
            device.getStatus().name(),
            device.getDeviceType().getSpecification(),
            device.getState(),
            device.getCreatedAt(),
            device.getLastSeen()
        );
    }
}
