package com.fogsense.gateway.dto;

public record StoredDevice(
    String deviceId,
    String tokenHash,
    String encryptedToken,
    String type,
    Integer version,
    String provisionedAt
) {}
