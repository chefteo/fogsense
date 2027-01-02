
package com.fogsense.registry.dto;

import com.fogsense.registry.entity.DeviceCommand;
import com.fogsense.registry.entity.CommandStatus;

import java.time.Instant;
import java.util.Map;

public record CommandResponse(
    String commandId,
    String deviceId,
    String name,
    String requestedBy,
    Map<String, Object> params,
    CommandStatus status,
    Instant createdAt,
    Instant deadline,
    Instant completedAt,
    String reason,
    String message,
    Map<String, Object> resultState,
    Integer httpStatus

) {

    public static CommandResponse from(
            DeviceCommand command) {

        return new CommandResponse(
            command.getCommandId(),
            command.getDeviceId(),
            command.getName(),
            command.getRequestedBy(),
            command.getParams(),
            command.getStatus(),
            command.getCreatedAt(),
            command.getDeadline(),
            command.getCompletedAt(),
            command.getReason(),
            command.getMessage(),
            command.getResultState(),
            command.getHttpStatus()
        );
    }
}
