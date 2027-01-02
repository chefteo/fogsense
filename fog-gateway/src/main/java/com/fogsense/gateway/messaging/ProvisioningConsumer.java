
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

        ProvisioningMessage provisioning =
            jsonMapper.readValue(
                message,
                ProvisioningMessage.class
            );

        if (provisioning.deviceId() == null ||
            provisioning.deviceId().isBlank() ||
            provisioning.token() == null ||
            provisioning.token().isBlank() ||
            provisioning.type() == null ||
            provisioning.type().isBlank() ||
            provisioning.version() == null) {

            System.err.println(
                "Invalid provisioning message"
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
                device.getDeviceId()
            );

        } else {

            System.out.println(
                "Device already exists: " +
                device.getDeviceId()
            );
        }
    }
}
