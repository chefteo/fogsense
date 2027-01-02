
package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.CommandMessage;
import com.fogsense.gateway.dto.CommandResultMessage;

import com.fogsense.gateway.service.CommandService;

import org.springframework.kafka.annotation.KafkaListener;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class CommandConsumer {

    private final CommandService commandService;

    private final CommandResultProducer resultProducer;

    private final JsonMapper jsonMapper;

    public CommandConsumer(
            CommandService commandService,
            CommandResultProducer resultProducer,
            JsonMapper jsonMapper) {

        this.commandService = commandService;

        this.resultProducer = resultProducer;

        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "commands")
    public void consume(String message) {

        CommandMessage command;

        try {

            command = jsonMapper.readValue(

                message,

                CommandMessage.class
            );

        } catch (RuntimeException exception) {

            System.err.println(
                "Malformed command message"
            );

            return;
        }

        if (command == null ||
            command.commandId() == null ||
            command.commandId().isBlank() ||
            command.deviceId() == null ||
            command.deviceId().isBlank()) {

            System.err.println(
                "Command has no valid identifier"
            );

            return;
        }

        CommandResultMessage result =
            commandService.executeCommand(command);

        try {

            resultProducer.publishResult(result)

                .get(35, TimeUnit.SECONDS);

            System.out.println(

                "Command processed: " +

                command.commandId() +

                " | Device: " +

                command.deviceId() +

                " | Status: " +

                result.status()
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                "Result publication interrupted",
                exception
            );

        } catch (ExecutionException |
                TimeoutException exception) {

            throw new IllegalStateException(
                "Command result publication failed",
                exception
            );
        }
    }
}

