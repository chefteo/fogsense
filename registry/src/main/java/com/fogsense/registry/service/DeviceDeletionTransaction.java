
package com.fogsense.registry.service;

import com.fogsense.registry.repository.DeviceRepository;
import com.fogsense.registry.repository.SiteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceDeletionTransaction {

    private final DeviceRepository deviceRepository;

    private final SiteRepository siteRepository;


    public DeviceDeletionTransaction(
            DeviceRepository deviceRepository,
            SiteRepository siteRepository) {

        this.deviceRepository = deviceRepository;
        this.siteRepository = siteRepository;
    }


    @Transactional
    public void deleteDevice(String deviceId) {

        deviceRepository.findByIdForUpdate(deviceId)

            .ifPresent(device -> {

                siteRepository.removeDeviceAssignments(
                    deviceId
                );

                deviceRepository.delete(device);
            });
    }
}
