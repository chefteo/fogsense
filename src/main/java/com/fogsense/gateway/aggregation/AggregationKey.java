
package com.fogsense.gateway.aggregation;

public record AggregationKey( //using this as a hash key for aggregation, so we need to make sure that the fields are immutable and have proper equals and hashCode implementations
    String deviceId,
    String bootId,
    String metric,
    String unit,
    long windowStart
) {}

