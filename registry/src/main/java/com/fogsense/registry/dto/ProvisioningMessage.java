package com.fogsense.registry.dto;

public record ProvisioningMessage(
    String deviceId,
    String token,
    String type,
    int version

) {}
