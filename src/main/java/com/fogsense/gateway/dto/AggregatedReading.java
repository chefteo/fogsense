
package com.fogsense.gateway.dto;

import java.time.Instant;

public record AggregatedReading(
    String deviceId,
    String bootId,
    String metric,
    String unit,
    Instant windowStart,
    Instant windowEnd,
    double min,
    double max,
    double avg,
    long count,
    long outOfRangeCount

) {}

