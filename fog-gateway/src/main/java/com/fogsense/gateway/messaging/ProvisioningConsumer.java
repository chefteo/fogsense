
package com.fogsense.gateway.messaging;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.dto.ProvisioningMessage;
import com.fogsense.gateway.repository.DeviceRegistry;
import com.fogsense.gateway.security.TokenCipher;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class ProvisioningConsumer {

    private final DeviceRegistry deviceRegistry;

    private final JsonMapper jsonMapper;

    private final TokenCipher tokenCipher;


    public ProvisioningConsumer(
            DeviceRegistry deviceRegistry,
            JsonMapper jsonMapper,
            TokenCipher tokenCipher) {

        this.deviceRegistry = deviceRegistry;

        this.jsonMapper = jsonMapper;

        this.tokenCipher = tokenCipher;
    }


    @KafkaListener(topics = "provisioning")
    public void consume(String message) {

        ProvisioningMessage provisioning;

        try {

            provisioning = jsonMapper.readValue(
                message,
                ProvisioningMessage.class
            );

        } catch (RuntimeException exception) {

            System.err.println(
                "Invalid provisioning JSON"
            );

            return;
        }

        if (provisioning == null ||

            provisioning.deviceId() == null ||

            !provisioning.deviceId().matches(
                "[A-Za-z0-9_.-]{1,64}"
            )) {

            System.err.println(
                "Invalid provisioning device ID"
            );

            return;
        }

        String operation = provisioning.operation();

        if (operation == null) {

            operation = "PROVISION";
        }

        switch (operation) {

            case "PROVISION" ->
                provisionDevice(provisioning);

            case "REVOKE" ->
                revokeDevice(provisioning.deviceId());

            default ->
                System.err.println(
                    "Unknown provisioning operation: " +
                    operation
                );
        }
    }


    private void provisionDevice(
            ProvisioningMessage provisioning) {

        if (provisioning.token() == null ||

            provisioning.token().isBlank() ||

            provisioning.token()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8)
                .length > 72 ||

            provisioning.type() == null ||

            provisioning.type().isBlank() ||

            provisioning.version() < 1) {

            System.err.println(
                "Invalid provisioning credentials or specification"
            );

            return;
        }

        if (deviceRegistry.containsDevice(
                provisioning.deviceId())) {

            System.out.println(
                "Device already exists: " +
                provisioning.deviceId()
            );

            return;
        }

        String encryptedToken =
            tokenCipher.encrypt(
                provisioning.token()
            );

        Device device = new Device(

            provisioning.deviceId(),

            provisioning.token(),

            encryptedToken,

            provisioning.type(),

            provisioning.version()
        );

        boolean added =
            deviceRegistry.provisionDevice(device);

        if (added) {

            System.out.println(
                "Device provisioned: " +
                provisioning.deviceId()
            );

        } else {

            System.out.println(
                "Device already exists: " +
                provisioning.deviceId()
            );
        }
    }


    private void revokeDevice(String deviceId) {

        deviceRegistry.removeDevice(deviceId);

        System.out.println(
            "Device revoked: " + deviceId
        );
    }
}

