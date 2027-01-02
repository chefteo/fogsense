
package com.fogsense.gateway.service;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.device.DeviceStatus;

import com.fogsense.gateway.dto.DeviceRegistrationRequest;
import com.fogsense.gateway.dto.DiscoveryMessage;
import com.fogsense.gateway.dto.DeviceEvent;

import com.fogsense.gateway.repository.DeviceRegistry;

import com.fogsense.gateway.messaging.DiscoveryProducer;
import com.fogsense.gateway.messaging.EventPublicationQueue;
import com.fogsense.gateway.security.EndpointValidator;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

@Service
public class DeviceService {

    private final DeviceRegistry deviceRegistry;
    private final DiscoveryProducer discoveryProducer;
    private final EventPublicationQueue publicationQueue;
    private final EndpointValidator endpointValidator;

    public DeviceService(
            DeviceRegistry deviceRegistry,
            DiscoveryProducer discoveryProducer,
            EventPublicationQueue publicationQueue,
            EndpointValidator endpointValidator) {

        this.deviceRegistry = deviceRegistry;
        this.discoveryProducer = discoveryProducer;
        this.publicationQueue = publicationQueue;
        this.endpointValidator = endpointValidator;
    }

public boolean registerDevice(
        DeviceRegistrationRequest request,
        String token) {

    // 1. Validate device endpoint
    if (!endpointValidator.isValid(
            request.deviceId(),
            request.endpoint())) {

        System.err.println(
            "Invalid device endpoint: " +
            request.deviceId()
        );

        return false;
    }

    // 2. Find authorized device
    Device device =
        deviceRegistry.findDevice(request.deviceId());

    // 3. Unknown device: publish discovery
    if (device == null) {

        DiscoveryMessage discovery =
            new DiscoveryMessage(
                request.deviceId(),
                request.bootId(),
                request.endpoint(),
                Instant.now(),
                request.info()
            );

        discoveryProducer.publishDiscovery(discovery);

        return false;
    }

    // 4. Verify device token
    if (!device.matchesToken(token)) {

        return false;
    }

    // 5. Verify authorized device type and version
    if (!device.matchesSpecification(request.info())) {

        System.err.println(
            "Device specification mismatch: " +
            request.deviceId()
        );

        return false;
    }

    // 6. Update device under its monitor
    synchronized (device) {

        DeviceStatus.Status previousStatus =
            device.getStatus();

        String previousBootId =
            device.getBootId();

        boolean newBoot =
            !Objects.equals(
                previousBootId,
                request.bootId()
            );

        boolean stateChanged =
            !Objects.equals(
                device.getState(),
                request.state()
            );

        DeviceStatus.Status newStatus =
            DeviceStatus.Status.valueOf(
                request.status()
            );

        device.heartbeat(
            request.bootId(),
            request.endpoint(),
            request.info(),
            request.state(),
            newStatus
        );

        Instant now = Instant.now();

        // 7. Publish status change
        if (previousStatus != newStatus || newBoot) {

            DeviceEvent statusEvent =
                new DeviceEvent(
                    device.getDeviceId(),
                    device.getBootId(),
                    null,
                    now,
                    UUID.randomUUID().toString(),
                    "STATUS_CHANGED",
                    null,
                    newStatus.name(),
                    "REGISTRATION",
                    null
                );

            publicationQueue.enqueue(statusEvent);
        }

        // 8. Publish state change
        if (stateChanged || newBoot) {

            DeviceEvent stateEvent =
                new DeviceEvent(
                    device.getDeviceId(),
                    device.getBootId(),
                    null,
                    now,
                    UUID.randomUUID().toString(),
                    "STATE_CHANGED",
                    new HashMap<>(request.state()),
                    null,
                    null,
                    Map.of()
                );

            publicationQueue.enqueue(stateEvent);
        }

        System.out.println(
            "Device registered: " +
            device.getDeviceId()
        );

        return true;
    }
}

}
