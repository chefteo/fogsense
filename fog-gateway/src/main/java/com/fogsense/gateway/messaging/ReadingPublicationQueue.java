package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.AggregatedReading;

import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class ReadingPublicationQueue {
    private final Queue<AggregatedReading> queue = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean sending = new AtomicBoolean(false);
    private final ReadingProducer readingProducer;

    public ReadingPublicationQueue(ReadingProducer readingProducer) {
        this.readingProducer = readingProducer;
    }

    public void enqueue(AggregatedReading reading) {
        queue.offer(reading);
    }

    @Scheduled(fixedDelay = 1000)
    public void publishNext(){

        if(!sending.compareAndSet(false, true)){
            return;
        }

        AggregatedReading reading = queue.peek();

        if(reading == null) {
            sending.set(false);
            return;
        }

        try{
            readingProducer.publishReading(reading)
                .whenComplete((result, error) -> {

                    try {

                        if (error == null) {

                            queue.poll();

                            System.out.println(
                                "Reading published: " +
                                reading.deviceId() +
                                " | Metric: " +
                                reading.metric() +
                                " | Offset: " +
                                result.getRecordMetadata().offset()
                            );

                        } else {

                            System.err.println(
                                "Reading publication failed: " +
                                reading.deviceId() +
                                " | Retaining for retry"
                            );
                        }

                    } finally {

                        sending.set(false);
                    }
                });

        } catch (RuntimeException exception) {

            System.err.println(
                "Could not initiate Kafka publication: " +
                exception.getMessage()
            );

            sending.set(false);
        }
    }
}