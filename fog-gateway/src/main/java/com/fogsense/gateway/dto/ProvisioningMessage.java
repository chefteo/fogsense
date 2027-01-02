
package com.fogsense.gateway.dto;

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
}
