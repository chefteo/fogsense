
package com.fogsense.registry.dto;

import java.time.Instant;
import java.util.Map;

public record DiscoveryMessage(

    String deviceId,
    String bootId,
    String endpoint,
    Instant discoveredAt,
    Map<String, Object> info
) {}
