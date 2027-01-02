
package com.fogsense.registry.service;

import com.fogsense.registry.dto.DeviceEvent;

import com.fogsense.registry.entity.Device;
import com.fogsense.registry.entity.DeviceStatus;

import com.fogsense.registry.repository.DeviceRepository;
import com.fogsense.registry.repository.ProcessedEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceEventService {

    private final DeviceRepository deviceRepository;

    private final ProcessedEventRepository
        processedEventRepository;


    public DeviceEventService(
            DeviceRepository deviceRepository,
            ProcessedEventRepository processedEventRepository) {

        this.deviceRepository = deviceRepository;

        this.processedEventRepository =
            processedEventRepository;
    }


    @Transactional
    public void processEvent(DeviceEvent event) { //Dirty checking is used for persistent deduplication.

        if (!isValid(event)) {

            return;
        }

        Device device =
            deviceRepository
                .findByIdForUpdate(event.deviceId())
                .orElse(null);

        if (device == null) {

            return;
        }

        String eventKey =
            event.deviceId() + ":" +
            event.bootId() + ":" +
            event.eventId();

        int inserted =
            processedEventRepository
                .insertIfAbsent(eventKey);

        if (inserted == 0) {

            return;
        }

        switch (event.type()) {

            case "STATUS_CHANGED" -> {

                DeviceStatus status =
                    DeviceStatus.valueOf(event.status());
                device.updateStatus(
                    status,
                    event.bootId(),
                    event.ts()
                );
            }

            case "STATE_CHANGED" -> {
                device.updateState(
                    event.state(),
                    event.bootId(),
                    event.ts()
                );
            }
        }

        System.out.println(
            "Processed event: " +
            event.eventId() +
            " | Device: " +
            event.deviceId() +
            " | Type: " +
            event.type()
        );
    }


    private boolean isValid(DeviceEvent event) {

        if (event == null ||
            event.deviceId() == null ||
            !event.deviceId().matches(
                "[A-Za-z0-9_.-]{1,64}"
            ) ||
            event.eventId() == null ||
            event.eventId().isBlank() ||
            event.eventId().length() > 200 ||
            event.bootId() == null ||
            event.bootId().isBlank() ||
            event.bootId().length() > 200 ||
            event.type() == null ||
            event.ts() == null) {
            return false;
        }

        return switch (event.type()) {

            case "STATUS_CHANGED" ->
                "ONLINE".equals(event.status()) ||
                "OFFLINE".equals(event.status());
            case "STATE_CHANGED" ->
                event.state() != null;
            default -> false;
        };
    }
}
