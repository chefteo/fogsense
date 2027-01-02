
package com.fogsense.registry.messaging;

import com.fogsense.registry.dto.CommandResultMessage;
import com.fogsense.registry.service.CommandResultService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class CommandResultConsumer {

    private final CommandResultService resultService;

    private final JsonMapper jsonMapper;


    public CommandResultConsumer(
            CommandResultService resultService,
            JsonMapper jsonMapper) {

        this.resultService = resultService;

        this.jsonMapper = jsonMapper;
    }


    @KafkaListener(topics = "command-results")
    public void consume(String message) {

        CommandResultMessage result;

        try {

            result = jsonMapper.readValue(

                message,

                CommandResultMessage.class
            );

        } catch (RuntimeException exception) {

            System.err.println(
                "Invalid command result JSON"
            );

            return;
        }

        resultService.processResult(result);
    }
}

