
package com.fogsense.registry.service;

import com.fogsense.registry.entity.Device;
import com.fogsense.registry.entity.DeviceType;

import com.fogsense.registry.dto.DeviceResponse;

import com.fogsense.registry.repository.DeviceRepository;
import com.fogsense.registry.repository.DeviceTypeRepository;
import com.fogsense.registry.repository.DiscoveredDeviceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Service
public class DeviceClaimTransaction {

    private final DeviceRepository deviceRepository;

    private final DeviceTypeRepository typeRepository;

    private final DiscoveredDeviceRepository
        discoveredRepository;


    public DeviceClaimTransaction(
            DeviceRepository deviceRepository,
            DeviceTypeRepository typeRepository,
            DiscoveredDeviceRepository discoveredRepository) {

        this.deviceRepository = deviceRepository;

        this.typeRepository = typeRepository;

        this.discoveredRepository = discoveredRepository;
    }


    @Transactional
    public DeviceResponse claim( //We separate the database transaction from the network operations. We don't want to hold a database transaction open while waiting for a physical device or Kafka.
            String deviceId,
            String name,
            String encryptedToken,
            String type,
            int version,
            Map<String, Object> specification) {

        if (deviceRepository.existsById(deviceId)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Device already claimed"
            );
        }

        DeviceType deviceType =
            typeRepository

                .findByTypeAndVersion(type, version)

                .orElseGet(() ->
                    typeRepository.save(
                        new DeviceType(
                            type,
                            version,
                            specification
                        )
                    )
                );

        if (!deviceType.getSpecification()
                .equals(specification)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Device specification mismatch"
            );
        }

        Device device = new Device(

            deviceId,
            name,
            deviceType,
            encryptedToken
        );

        deviceRepository.save(device);
        discoveredRepository.deleteById(deviceId);
        return DeviceResponse.from(device);
    }
}
