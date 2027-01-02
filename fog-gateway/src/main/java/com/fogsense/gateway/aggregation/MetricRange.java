
package com.fogsense.gateway.aggregation;

public record MetricRange(double min, double max) {

    public MetricRange {

        if (!Double.isFinite(min) ||
            !Double.isFinite(max) ||
            min > max) {

            throw new IllegalArgumentException(
                "Invalid metric range"
            );
        }
    }

    public boolean isOutOfRange(double value) {

        return value < min || value > max;
    }
}

