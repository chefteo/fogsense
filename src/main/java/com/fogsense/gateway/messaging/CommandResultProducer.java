package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.CommandResultMessage;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

@Component
public class CommandResultProducer {
    
    private static final String TOPIC = "command-results";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public CommandResultProducer(KafkaTemplate<String, String> kafkaTemplate,JsonMapper jsonMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    public CompletableFuture<SendResult<String, String>>
            publishResult(CommandResultMessage result) {

        String message =
            jsonMapper.writeValueAsString(result);

        return kafkaTemplate.send(

            TOPIC,
            result.deviceId(),
            message
        );
    }


}
