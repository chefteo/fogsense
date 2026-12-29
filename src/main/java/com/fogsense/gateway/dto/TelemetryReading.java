package com.fogsense.gateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;



public record TelemetryReading(
    @NotBlank String metric,

    @NotNull Double value,

    String unit,

    @NotNull Instant ts
) {}
