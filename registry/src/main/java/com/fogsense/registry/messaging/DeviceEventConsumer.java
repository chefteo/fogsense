
package com.fogsense.registry.messaging;

import com.fogsense.registry.dto.DeviceEvent;
import com.fogsense.registry.service.DeviceEventService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class DeviceEventConsumer {

    private final DeviceEventService eventService;
    private final JsonMapper jsonMapper;


    public DeviceEventConsumer(
            DeviceEventService eventService,
            JsonMapper jsonMapper) {
        this.eventService = eventService;
        this.jsonMapper = jsonMapper;
    }


    @KafkaListener(topics = "events")
    public void consume(String message) {

        DeviceEvent event;

        try {
            event = jsonMapper.readValue(
                message,
                DeviceEvent.class
            );
        } catch (RuntimeException exception) {

            System.err.println(
                "Invalid device event JSON"
            );
            return;
        }

        eventService.processEvent(event);
    }
}

