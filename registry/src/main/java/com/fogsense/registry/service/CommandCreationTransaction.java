
package com.fogsense.registry.service;

import com.fogsense.registry.dto.ExecuteCommandRequest;
import com.fogsense.registry.dto.CommandResponse;

import com.fogsense.registry.entity.Device;
import com.fogsense.registry.entity.DeviceCommand;

import com.fogsense.registry.repository.DeviceRepository;
import com.fogsense.registry.repository.DeviceCommandRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@Service
public class CommandCreationTransaction {

    private final DeviceRepository deviceRepository;

    private final DeviceCommandRepository commandRepository;

    private final DeviceAccessService accessService;

    private final CommandValidator validator;


    public CommandCreationTransaction(
            DeviceRepository deviceRepository,
            DeviceCommandRepository commandRepository,
            DeviceAccessService accessService,
            CommandValidator validator) {

        this.deviceRepository = deviceRepository;

        this.commandRepository = commandRepository;

        this.accessService = accessService;

        this.validator = validator;
    }


    @Transactional
    public CommandResponse createCommand(
            String deviceId,
            ExecuteCommandRequest request,
            String userId,
            String role) {

        accessService.requireDeviceAccess(

            userId,

            role,

            deviceId
        );

        Device device =
            deviceRepository.findById(deviceId)

                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Device not found"
                    )
                );

        Map<String, Object> params =
            request.params() == null

                ? Map.of()

                : request.params();

        validator.validate(

            device.getDeviceType().getSpecification(),

            request.name(),

            params,

            role
        );

        DeviceCommand command = new DeviceCommand(

            UUID.randomUUID().toString(),

            deviceId,

            request.name(),

            userId,

            params
        );

        return CommandResponse.from(
            commandRepository.save(command)
        );
    }
}

