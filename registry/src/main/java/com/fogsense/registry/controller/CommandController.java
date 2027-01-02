
package com.fogsense.registry.controller;

import com.fogsense.registry.dto.CommandResponse;
import com.fogsense.registry.dto.ExecuteCommandRequest;

import com.fogsense.registry.service.CommandService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommandController {

    private final CommandService commandService;

    // Temporary development identity.
    // Replace during Keycloak integration.

    private static final String USER_ID = "dev-admin";

    private static final String ROLE = "ADMIN";


    public CommandController(
            CommandService commandService) {

        this.commandService = commandService;
    }


    @PostMapping("/devices/{deviceId}/commands")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CommandResponse executeCommand(

            @PathVariable String deviceId,

            @Valid @RequestBody
            ExecuteCommandRequest request) {

        return commandService.executeCommand(

            deviceId,

            request,

            USER_ID,

            ROLE
        );
    }


    @GetMapping("/commands/{commandId}")
    public CommandResponse getCommand(

            @PathVariable String commandId) {

        return commandService.getCommand(

            commandId,

            USER_ID,

            ROLE
        );
    }


    @GetMapping("/devices/{deviceId}/commands")
    public List<CommandResponse> getHistory(

            @PathVariable String deviceId,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return commandService.getDeviceHistory(

            deviceId,

            USER_ID,

            ROLE,

            page,

            size
        );
    }
}

