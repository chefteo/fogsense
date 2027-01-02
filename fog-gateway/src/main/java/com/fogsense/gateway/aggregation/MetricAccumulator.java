
package com.fogsense.gateway.aggregation;

public class MetricAccumulator {

    private double min = Double.POSITIVE_INFINITY; // so that the first measurement is the minimum
    private double max = Double.NEGATIVE_INFINITY; // same as above, but for maximum
    private double sum = 0.0;
    private long count = 0;
    private long outOfRangeCount = 0;
    
    public void add(double value, boolean outOfRange) {

        min = Math.min(min, value);
        max = Math.max(max, value);

        sum += value;

        count++;

        if (outOfRange) {

            outOfRangeCount++;
        }
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getSum() {
        return sum;
    }

    public long getCount() {
        return count;
    }

    public long getOutOfRangeCount() {
        return outOfRangeCount;
    }

    public double getAverage() {

        if (count == 0) {
            return 0.0;
        }

        return sum / count;
    }
}
