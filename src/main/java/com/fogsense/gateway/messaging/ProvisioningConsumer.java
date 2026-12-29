package com.fogsense.gateway.messaging;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.dto.ProvisioningMessage;
import com.fogsense.gateway.repository.DeviceRegistry;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class ProvisioningConsumer {

    private final DeviceRegistry deviceRegistry;
    private final JsonMapper jsonMapper;
    
    public ProvisioningConsumer(DeviceRegistry deviceRegistry, JsonMapper jsonMapper) {
        this.deviceRegistry = deviceRegistry;
        this.jsonMapper = jsonMapper;
    }

    
    @KafkaListener(topics = "provisioning") 
    public void consume(String message) {
        System.out.println("Received provisioning message: " + message);
        
        
            ProvisioningMessage provisioningMessage = jsonMapper.readValue(message, ProvisioningMessage.class);

            if(provisioningMessage.deviceId() == null || provisioningMessage.token() == null || provisioningMessage.deviceId().isBlank() ||  provisioningMessage.token().isBlank() ) {
                System.out.println("Invalid provisioning message: missing deviceId or token");
                return;
            }
            

            Device device = new Device(provisioningMessage.deviceId(), provisioningMessage.token());

            boolean added = deviceRegistry.provisionDevice(device);

            if (added) {
                System.out.println("Device provisioned: " + device.getDeviceId());
            } else {
                System.out.println("Device already exists: " + device.getDeviceId());
            }

    }

}
