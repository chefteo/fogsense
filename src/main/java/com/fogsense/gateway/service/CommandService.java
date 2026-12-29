package com.fogsense.gateway.service;

import com.fogsense.gateway.client.DeviceHttpClient;

import com.fogsense.gateway.device.Device;

import com.fogsense.gateway.dto.CommandMessage;
import com.fogsense.gateway.dto.CommandResultMessage;
import com.fogsense.gateway.dto.DeviceCommandRequest;
import com.fogsense.gateway.dto.DeviceCommandResponse;

import com.fogsense.gateway.repository.DeviceRegistry;
import com.fogsense.gateway.security.TokenCipher;

import org.springframework.stereotype.Service;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;

import java.time.Instant;

import java.util.Map;


public class CommandService {
    private final DeviceRegistry deviceRegistry;
    private final TokenCipher tokenCipher;
    private final DeviceHttpClient deviceHttpClient;
    private final JsonMapper jsonMapper;

    public CommandService(
            DeviceRegistry deviceRegistry,
            TokenCipher tokenCipher,
            DeviceHttpClient deviceHttpClient,
            JsonMapper jsonMapper
    ){
        this.deviceRegistry = deviceRegistry;

        this.tokenCipher = tokenCipher;

        this.deviceHttpClient = deviceHttpClient;

        this.jsonMapper = jsonMapper;
    }

    public CommandResultMessage executeCommand( CommandMessage command){

        if (command.commandId() == null ||
            command.commandId().isBlank() ||
            command.commandId().length() > 100 ||
            command.deviceId() == null ||
            command.deviceId().isBlank() ||
            command.name() == null ||
            command.name().isBlank()) {

            return createResult(
                command,
                "REJECTED",
                "INVALID_REQUEST",
                "Invalid command message",
                null
            );
        }

        Device device =
            deviceRegistry.findDevice(
                command.deviceId()
            );

        if (device == null) {

            return createResult(
                command,
                "REJECTED",
                "UNKNOWN_DEVICE",
                "Device is not authorized",
                null
            );
        }

        String endpoint;

        String encryptedToken;

        synchronized (device) {

            endpoint = device.getEndpoint();

            encryptedToken =
                device.getEncryptedToken();
        }

        if (endpoint == null ||
            endpoint.isBlank()) {

            return createResult(
                command,
                "REJECTED",
                "DEVICE_NOT_REGISTERED",
                "Device has no registered endpoint",
                null
            );
        }

        String token;

        try {

            token =
                tokenCipher.decrypt(encryptedToken);

        } catch (RuntimeException exception) {

            return createResult(
                command,
                "FAILED",
                "CREDENTIAL_ERROR",
                "Could not recover device credentials",
                null
            );
        }

        DeviceCommandRequest request =
            new DeviceCommandRequest(

                command.commandId(),

                command.name(),

                command.params() == null
                    ? Map.of()
                    : command.params()
            );

        HttpResponse<String> response;

        try {

            response =
                deviceHttpClient.sendCommand(
                    endpoint,
                    token,
                    request
                );

        } catch (HttpTimeoutException exception) {

            return createResult(
                command,
                "FAILED",
                "TIMEOUT",
                "Device response timed out",
                null
            );

        } catch (IOException exception) {

            return createResult(
                command,
                "FAILED",
                "COMMUNICATION_ERROR",
                "Could not communicate with device",
                null
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                "Command execution interrupted",
                exception
            );

        } catch (RuntimeException exception) {

            return createResult(
                command,
                "FAILED",
                "REQUEST_ERROR",
                "Could not construct device request",
                null
            );
        }

        return interpretResponse(
            command,
            response
        );
    }

    private CommandResultMessage interpretResponse(
            CommandMessage command,
            HttpResponse<String> response) {

        int httpStatus = response.statusCode();

        if (httpStatus == 401) {

            return createResult(
                command,
                "REJECTED",
                "UNAUTHORIZED",
                "Device rejected authentication",
                httpStatus
            );
        }

        if (httpStatus != 200 &&
            httpStatus != 400 &&
            httpStatus != 503) {

            return createResult(
                command,
                "FAILED",
                "UNEXPECTED_RESPONSE",
                "Unexpected device HTTP response",
                httpStatus
            );
        }

        DeviceCommandResponse deviceResponse;

        try {

            deviceResponse =
                jsonMapper.readValue(

                    response.body(),

                    DeviceCommandResponse.class
                );

        } catch (RuntimeException exception) {

            return createResult(
                command,
                "FAILED",
                "INVALID_RESPONSE",
                "Invalid device response body",
                httpStatus
            );
        }

        if (deviceResponse == null ||
            (deviceResponse.commandId() != null &&
            !command.commandId().equals(
                deviceResponse.commandId()
            ))) {

            return createResult(
                command,
                "FAILED",
                "INVALID_RESPONSE",
                "Invalid command response",
                httpStatus
            );
        }

        String expectedStatus =
            httpStatus == 200
                ? "EXECUTED"
                : "REJECTED";

        if (!expectedStatus.equals(
                deviceResponse.status())) {

            return createResult(
                command,
                "FAILED",
                "INVALID_RESPONSE",
                "Inconsistent device response",
                httpStatus
            );
        }

        return new CommandResultMessage(

            command.commandId(),

            command.deviceId(),

            deviceResponse.status(),

            deviceResponse.reason(),

            deviceResponse.message(),

            deviceResponse.state(),

            deviceResponse.changed(),

            deviceResponse.duplicate(),

            httpStatus,

            Instant.now()
        );
    }

    private CommandResultMessage createResult(
            CommandMessage command,
            String status,
            String reason,
            String message,
            Integer httpStatus) {

        return new CommandResultMessage(

            command.commandId(),

            command.deviceId(),

            status,

            reason,

            message,

            null,

            null,

            null,

            httpStatus,

            Instant.now()
        );
    }
}

