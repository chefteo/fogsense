package com.fogsense.gateway.dto;

import java.time.Instant;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;


public record DeviceRegistrationRequest(
    @NotBlank
    String deviceId,
    @NotBlank
    String bootId,

    @NotBlank
    String endpoint,

    @NotNull
    Map<String, Object> info,

    @NotNull
    Map<String, Object> state,

    @NotBlank
    @Pattern(regexp = "ONLINE|OFFLINE")
    String status,

    @NotNull
    Instant ts
){}
