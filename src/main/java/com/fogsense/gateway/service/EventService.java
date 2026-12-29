package com.fogsense.gateway.service;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.device.DeviceStatus;
import com.fogsense.gateway.dto.DeviceEvent;
import com.fogsense.gateway.repository.DeviceRegistry;
import com.fogsense.gateway.messaging.EventPublicationQueue;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class EventService {
    private static final Set<String> VALID_REASONS =
        Set.of(
            "RANDOM",
            "FAULT_INJECTED",
            "RECOVERED",
            "FAULT_CLEARED"
        );

    private final DeviceRegistry deviceRegistry;

    private final EventPublicationQueue publicationQueue;

    public EventService(
            DeviceRegistry deviceRegistry,
            EventPublicationQueue publicationQueue) {

        this.deviceRegistry = deviceRegistry;

        this.publicationQueue = publicationQueue;
    }

    public EventResult receiveEvent(
            String deviceId,
            DeviceEvent event,
            String token) {

        if (!deviceId.equals(event.deviceId())) {

            return EventResult.INVALID_PAYLOAD;
        }

        Device device =
            deviceRegistry.findDevice(deviceId);

        if (device == null) {

            return EventResult.NOT_REGISTERED;
        }

        if (!device.matchesToken(token)) {

            return EventResult.INVALID_TOKEN;
        }

        synchronized (device) {

            if (!device.isRegisteredForBoot(
                    event.bootId())) {

                return EventResult.NOT_REGISTERED;
            }

            if (device.isDuplicate(event.seq())) {

                device.updateLastSeen();

                return EventResult.DUPLICATE;
            }

            switch (event.type()) {

                case "STATE_CHANGED":

                    if (event.state() == null || event.cause() == null) {

                        return EventResult.INVALID_PAYLOAD;
                    }

                    device.updateState(event.state());

                    break;

                case "STATUS_CHANGED":

                    if (!"ONLINE".equals(event.status()) &&
                        !"OFFLINE".equals(event.status())) {

                        return EventResult.INVALID_PAYLOAD;
                    }

                    if (event.reason() == null ||
                        !VALID_REASONS.contains(
                            event.reason())) {

                        return EventResult.INVALID_PAYLOAD;
                    }

                    device.updateStatus(
                        DeviceStatus.Status.valueOf(
                            event.status()
                        )
                    );

                    break;

                default:

                    return EventResult.INVALID_PAYLOAD;
            }

            publicationQueue.enqueue(event);

            device.markReceived(event.seq());

            System.out.println(
                "Event accepted: " +
                event.eventId() +
                " | Device: " + deviceId +
                " | Type: " + event.type() +
                " | Seq: " + event.seq()
            );

            return EventResult.ACCEPTED;
        }
    }
}
