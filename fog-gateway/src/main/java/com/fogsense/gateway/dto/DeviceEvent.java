package com.fogsense.gateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;
import java.util.Map;

public record DeviceEvent(
    @NotBlank String deviceId,

    @NotBlank String bootId,

    @NotNull @Positive Long seq,

    @NotNull Instant ts,

    @NotBlank String eventId,

    @NotBlank
    @Pattern(regexp = "STATE_CHANGED|STATUS_CHANGED")
    String type,

    Map<String, Object> state,

    String status,

    String reason,

    Map<String, Object> cause
) {}
