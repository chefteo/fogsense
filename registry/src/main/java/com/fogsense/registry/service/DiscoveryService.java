package com.fogsense.registry.service;

import com.fogsense.registry.dto.DiscoveryMessage;
import com.fogsense.registry.entity.DiscoveredDevice;

import com.fogsense.registry.repository.DeviceRepository;
import com.fogsense.registry.repository.DiscoveredDeviceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DiscoveryService {

    private final DeviceRepository deviceRepository;

    private final DiscoveredDeviceRepository
        discoveredDeviceRepository;


    public DiscoveryService(
            DeviceRepository deviceRepository,
            DiscoveredDeviceRepository
                discoveredDeviceRepository) {

        this.deviceRepository = deviceRepository;

        this.discoveredDeviceRepository =
            discoveredDeviceRepository;
    }


    @Transactional //ensure the database operations are atomic and consistent
    public void processDiscovery(
            DiscoveryMessage message) {

        if (deviceRepository.existsById(
                message.deviceId())) {

            return;
        }

        DiscoveredDevice device =
            discoveredDeviceRepository

                .findById(message.deviceId())

                .orElseGet(() ->
                    new DiscoveredDevice(

                        message.deviceId(),
                        message.bootId(),
                        message.endpoint(),
                        message.info(),
                        message.discoveredAt()
                    )
                );

        device.refresh(

            message.bootId(),
            message.endpoint(),
            message.info(),
            message.discoveredAt()
        );

        discoveredDeviceRepository.save(device);

        System.out.println(
            "Discovered device: " +
            message.deviceId()
        );
    }


@Transactional(readOnly = true)
public List<DiscoveredDevice> getDiscoveredDevices() {

    return discoveredDeviceRepository
        .findUnclaimedDevices();
}
}

