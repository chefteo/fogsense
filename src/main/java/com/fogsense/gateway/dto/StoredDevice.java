package com.fogsense.gateway.dto;

public record StoredDevice(
    String deviceId,
    String tokenHash,
    String provisionedAt
) {}
