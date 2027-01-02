package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.AggregatedReading;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

@Component
public class ReadingProducer {
    private static final String TOPIC = "readings";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public ReadingProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }
    
    public CompletableFuture<SendResult<String,String>> publishReading(AggregatedReading reading){

        String message = jsonMapper.writeValueAsString(reading);
        return kafkaTemplate.send(TOPIC, reading.deviceId() , message);
    }
}
