
package com.fogsense.registry.dto;

import java.time.Instant;
import java.util.Map;

public record DeviceEvent(
    String deviceId,
    String bootId,
    Long seq,
    Instant ts,
    String eventId,
    String type,
    Map<String, Object> state,
    String status,
    String reason,
    Map<String, Object> cause

) {}

