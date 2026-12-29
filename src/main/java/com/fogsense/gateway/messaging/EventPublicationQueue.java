package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.DeviceEvent;

import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class EventPublicationQueue {
    private final Queue<DeviceEvent> queue = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean sending = new AtomicBoolean(false);
    private final EventProducer eventProducer;
    
    public EventPublicationQueue(EventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }

    public void enqueue(DeviceEvent event) {
        queue.offer(event);
    }

    @Scheduled(fixedDelay = 1000)
    public void publishNext() {

        if (!sending.compareAndSet(false, true)) {

            return;
        }

        DeviceEvent event = queue.peek();

        if (event == null) {

            sending.set(false);

            return;
        }

        try {

            eventProducer.publishEvent(event)
                .whenComplete((result, error) -> {

                    try {

                        if (error == null) {

                            queue.poll();

                            System.out.println(
                                "Event published: " +
                                event.eventId() +
                                " | Type: " +
                                event.type()
                            );

                        } else {

                            System.err.println(
                                "Event publication failed: " +
                                event.eventId() +
                                " | Retaining for retry"
                            );
                        }

                    } finally {

                        sending.set(false);
                    }
                });

        } catch (RuntimeException exception) {

            System.err.println(
                "Could not publish event: " +
                exception.getMessage()
            );

            sending.set(false);
        }
    }
}

