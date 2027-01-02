package com.fogsense.gateway.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TelemetryBatch(
    @NotBlank String deviceId,

    @NotBlank String bootId,

    @NotNull @Positive Long seq,

    @NotNull Instant ts,

    @NotEmpty List<@NotNull @Valid TelemetryReading> readings
) {}
