package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.DeviceEvent;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

@Component
public class EventProducer {
    private static final String TOPIC = "events";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public EventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

public CompletableFuture<SendResult<String, String>> publishEvent(DeviceEvent event) {

        String message = jsonMapper.writeValueAsString(event);
        return kafkaTemplate.send(TOPIC, event.deviceId() , message);
    }
}
