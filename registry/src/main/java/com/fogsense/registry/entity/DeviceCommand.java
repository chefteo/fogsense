
package com.fogsense.registry.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.HashMap;

@Entity
@Table(
    name = "device_commands",
    indexes = {

        @Index(
            name = "idx_commands_device_created",
            columnList = "device_id, created_at"
        ),

        @Index(
            name = "idx_commands_status_deadline",
            columnList = "status, deadline"
        )
    }
)
public class DeviceCommand {

    @Id
    @Column(name = "command_id", length = 100)
    private String commandId;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String requestedBy;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> params;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CommandStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant deadline;

    private Instant completedAt;

    private String reason;

    @Column(length = 2000)
    private String message;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> resultState;

    private Integer httpStatus;


    protected DeviceCommand() {
    }


    public DeviceCommand(
            String commandId,
            String deviceId,
            String name,
            String requestedBy,
            Map<String, Object> params) {

        this.commandId = commandId;
        this.deviceId = deviceId;
        this.name = name;
        this.requestedBy = requestedBy;

        this.params = new HashMap<>(params);

        this.status = CommandStatus.PENDING;

        this.createdAt = Instant.now();

        this.deadline = createdAt.plusSeconds(60);
    }


    public void complete(
            CommandStatus status,
            String reason,
            String message,
            Map<String, Object> resultState,
            Integer httpStatus,
            Instant completedAt) {

        if (this.status != CommandStatus.PENDING) {

            return;
        }

        this.status = status;
        this.reason = reason;
        this.message = message;

        this.resultState = resultState == null
            ? null
            : new HashMap<>(resultState);

        this.httpStatus = httpStatus;
        this.completedAt = completedAt;
    }


    public String getCommandId() {
        return commandId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getName() {
        return name;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public CommandStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public String getReason() {
        return reason;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, Object> getResultState() {
        return resultState;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }
}

