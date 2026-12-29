
package com.fogsense.gateway.aggregation;

public record AggregationKey(
    String deviceId,
    String bootId,
    String metric,
    String unit,
    long windowStart
) {}

