
package com.fogsense.registry.messaging;

import com.fogsense.registry.dto.CommandMessage;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

@Component
public class CommandProducer {

    private final KafkaTemplate<String, String>
        kafkaTemplate;

    private final JsonMapper jsonMapper;


    public CommandProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper) {

        this.kafkaTemplate = kafkaTemplate;

        this.jsonMapper = jsonMapper;
    }


    public CompletableFuture<SendResult<String, String>>
            publishCommand(CommandMessage command) {

        String message =
            jsonMapper.writeValueAsString(command);

        return kafkaTemplate.send(

            "commands",

            command.deviceId(),

            message
        );
    }
}
