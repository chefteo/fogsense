
package com.fogsense.registry.service;

import com.fogsense.registry.dto.CommandMessage;
import com.fogsense.registry.dto.CommandResponse;
import com.fogsense.registry.dto.ExecuteCommandRequest;

import com.fogsense.registry.repository.DeviceCommandRepository;

import com.fogsense.registry.entity.DeviceCommand;

import com.fogsense.registry.messaging.CommandProducer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.PageRequest;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CommandService {

    private final CommandCreationTransaction creationTransaction;

    private final DeviceCommandRepository commandRepository;

    private final CommandProducer commandProducer;

    private final DeviceAccessService accessService;


    public CommandService(
            CommandCreationTransaction creationTransaction,
            DeviceCommandRepository commandRepository,
            CommandProducer commandProducer,
            DeviceAccessService accessService) {

        this.creationTransaction = creationTransaction;

        this.commandRepository = commandRepository;

        this.commandProducer = commandProducer;

        this.accessService = accessService;
    }


    public CommandResponse executeCommand(
            String deviceId,
            ExecuteCommandRequest request,
            String userId,
            String role) {

        CommandResponse command =
            creationTransaction.createCommand(

                deviceId,

                request,

                userId,

                role
            );

        CommandMessage message = new CommandMessage(

            command.commandId(),

            command.deviceId(),

            command.name(),

            command.params()
        );

        try {

            commandProducer.publishCommand(message)

                .whenComplete((result, error) -> {

                    if (error == null) {

                        System.out.println(
                            "Command published: " +
                            command.commandId()
                        );

                    } else {

                        System.err.println(
                            "Command publication unconfirmed: " +
                            command.commandId()
                        );
                    }
                });

        } catch (RuntimeException exception) {

            System.err.println(
                "Could not initiate command publication: " +
                command.commandId()
            );
        }

        return command;
    }


    @Transactional(readOnly = true)
    public CommandResponse getCommand(
            String commandId,
            String userId,
            String role) {

        DeviceCommand command =
            commandRepository.findById(commandId)

                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Command not found"
                    )
                );

        accessService.requireDeviceAccess(

            userId,

            role,

            command.getDeviceId()
        );

        return CommandResponse.from(command);
    }


    @Transactional(readOnly = true)
    public List<CommandResponse> getDeviceHistory(
            String deviceId,
            String userId,
            String role,
            int page,
            int size) {

        accessService.requireDeviceAccess(

            userId,

            role,

            deviceId
        );

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid pagination"
            );
        }

        return commandRepository

            .findByDeviceIdOrderByCreatedAtDesc(

                deviceId,

                PageRequest.of(page, size)
            )

            .map(CommandResponse::from)

            .getContent();
    }
}

