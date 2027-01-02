
package com.fogsense.gateway.aggregation;

import com.fogsense.gateway.dto.AggregatedReading;
import com.fogsense.gateway.dto.TelemetryReading;
import com.fogsense.gateway.messaging.ReadingPublicationQueue;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

@Service
public class AggregationService {

    private static final long WINDOW_SIZE_MS = 30_000L;

    private final Map<AggregationKey, MetricAccumulator>
        accumulators = new HashMap<>();
    private final ReadingPublicationQueue publicationQueue;

    public AggregationService(
        ReadingPublicationQueue publicationQueue) {

        this.publicationQueue = publicationQueue;
    }

    public synchronized void addReading(

            String deviceId,

            String bootId,

            TelemetryReading reading,

            MetricRange range) {

        long now = System.currentTimeMillis();

        long windowStart =
            (now / WINDOW_SIZE_MS) * WINDOW_SIZE_MS;

        AggregationKey key = new AggregationKey(

            deviceId,

            bootId,

            reading.metric(),

            reading.unit(),

            windowStart
        );

        MetricAccumulator accumulator =
            accumulators.computeIfAbsent(

                key,

                k -> new MetricAccumulator()
            );

        boolean outOfRange =
            range.isOutOfRange(reading.value());

        accumulator.add(

            reading.value(),

            outOfRange
        );
    }

    public synchronized List<AggregatedReading>
            collectExpiredWindows() {

        long now = System.currentTimeMillis();

        List<AggregatedReading> completed =
            new ArrayList<>();

        Iterator<Map.Entry<
            AggregationKey, MetricAccumulator>>
            iterator = accumulators.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<AggregationKey, MetricAccumulator>
                entry = iterator.next();

            AggregationKey key = entry.getKey();

            MetricAccumulator accumulator =
                entry.getValue();

            long windowEnd =
                key.windowStart() + WINDOW_SIZE_MS;

            if (now >= windowEnd) {

                if (accumulator.getCount() > 0) {

                    AggregatedReading result =
                        new AggregatedReading(

                            key.deviceId(),

                            key.bootId(),

                            key.metric(),

                            key.unit(),

                            Instant.ofEpochMilli(
                                key.windowStart()
                            ),

                            Instant.ofEpochMilli(
                                windowEnd
                            ),

                            accumulator.getMin(),

                            accumulator.getMax(),

                            accumulator.getAverage(),

                            accumulator.getCount(),

                            accumulator.getOutOfRangeCount()
                        );

                    completed.add(result);
                }

                iterator.remove();
            }
        }

        return completed;
    }

    @Scheduled(fixedRate = 1000)
    public void flushExpiredWindows() {

        List<AggregatedReading> completed =
            collectExpiredWindows();

        for (AggregatedReading reading : completed) {

                publicationQueue.enqueue(reading);

                System.out.println(
                    "Aggregation completed: " +
                    reading.deviceId() +
                    " | Metric: " +
                    reading.metric() +
                    " | Count: " +
                    reading.count()
                );
            }
    }
}

