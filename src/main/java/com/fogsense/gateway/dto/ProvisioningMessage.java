package com.fogsense.gateway.dto;

public record ProvisioningMessage(
        String deviceId,
        String token,
        String type,
        Integer version
) {}
