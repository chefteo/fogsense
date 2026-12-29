package com.fogsense.gateway.service;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.device.DeviceStatus;
import com.fogsense.gateway.dto.DeviceRegistrationRequest;
import com.fogsense.gateway.repository.DeviceRegistry;

import org.springframework.stereotype.Service;

@Service
public class DeviceService {

    private final DeviceRegistry deviceRegistry;

    public DeviceService(DeviceRegistry deviceRegistry) {
        this.deviceRegistry = deviceRegistry;
    }

    public boolean registerDevice(
            DeviceRegistrationRequest request,
            String token) {

        Device device =
            deviceRegistry.findDevice(request.deviceId());

        // Unknown device
        if (device == null) {

            System.out.println(
                "Unknown device: " + request.deviceId()
            );

            // TODO: Publish Kafka discovery event

            return false;
        }

        // Invalid token
        if (!device.matchesToken(token)) {

            System.out.println("Invalid device token");

            return false;
        }

        
        device.heartbeat(
            request.bootId(),
            request.endpoint(),
            request.info(),
            request.state(),
            DeviceStatus.Status.valueOf(request.status())
        );

        System.out.println(
            "Device registered: " + device.getDeviceId()
        );

        return true;
    }
}