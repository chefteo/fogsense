
package com.fogsense.registry.service;

import com.fogsense.registry.dto.CommandResultMessage;

import com.fogsense.registry.entity.DeviceCommand;
import com.fogsense.registry.entity.CommandStatus;

import com.fogsense.registry.repository.DeviceCommandRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class CommandResultService {

    private final DeviceCommandRepository commandRepository;


    public CommandResultService(
            DeviceCommandRepository commandRepository) {

        this.commandRepository = commandRepository;
    }


    @Transactional
    public void processResult(
            CommandResultMessage result) {

        if (result == null ||

            result.commandId() == null ||

            result.deviceId() == null ||

            result.status() == null) {

            return;
        }

        DeviceCommand command =
            commandRepository

                .findByIdForUpdate(result.commandId())

                .orElse(null);

        if (command == null) {

            return;
        }

        if (!command.getDeviceId()
                .equals(result.deviceId())) {

            return;
        }

        if (command.getStatus() != CommandStatus.PENDING) {

            return;
        }

        CommandStatus status;

        switch (result.status()) {

            case "EXECUTED" ->
                status = CommandStatus.EXECUTED;

            case "REJECTED" ->
                status = CommandStatus.REJECTED;

            case "FAILED", "TIMEOUT" ->
                status = CommandStatus.TIMEOUT;

            default -> {

                return;
            }
        }

        String message = result.message();

        if (message != null && message.length() > 2000) {

            message = message.substring(0, 2000);
        }

        command.complete(

            status,

            result.reason(),

            message,

            result.state(),

            result.httpStatus(),

            Instant.now()
        );

        System.out.println(

            "Command completed: " +

            command.getCommandId() +

            " | Status: " +

            status
        );
    }
}

