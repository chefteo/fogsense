
package com.fogsense.registry.dto;

public record ProvisioningMessage(

    String deviceId,
    String token,
    String type,
    int version,
    String operation

) {

    public ProvisioningMessage(
            String deviceId,
            String token,
            String type,
            int version) {
        this(
            deviceId,
            token,
            type,
            version,
            "PROVISION"
        );
    }

    public static ProvisioningMessage revoke(
            String deviceId) {
        return new ProvisioningMessage(
            deviceId,
            null,
            null,
            0,
            "REVOKE"
        );
    }
}


