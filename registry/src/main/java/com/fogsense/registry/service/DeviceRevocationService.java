
package com.fogsense.registry.service;

import com.fogsense.registry.dto.ProvisioningMessage;

import com.fogsense.registry.messaging.ProvisioningProducer;

import com.fogsense.registry.repository.DeviceRepository;

import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Service
public class DeviceRevocationService {

    private final DeviceRepository deviceRepository;
    private final DeviceDeletionTransaction deletionTransaction;
    private final ProvisioningProducer provisioningProducer;


    public DeviceRevocationService(
            DeviceRepository deviceRepository,
            DeviceDeletionTransaction deletionTransaction,
            ProvisioningProducer provisioningProducer) {

        this.deviceRepository = deviceRepository;
        this.deletionTransaction = deletionTransaction;
        this.provisioningProducer = provisioningProducer;
    }


    public synchronized void revokeDevice(
            String deviceId) {

        if (!deviceRepository.existsById(deviceId)) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Device not found"
            );
        }

        try {

            provisioningProducer
                .publishProvisioning(
                    ProvisioningMessage.revoke(deviceId)
                )
                .get(35, TimeUnit.SECONDS);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Revocation interrupted"
            );

        } catch (ExecutionException |
            TimeoutException |
            RuntimeException exception) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Revocation unconfirmed"
            );
        }

        deletionTransaction.deleteDevice(deviceId);

        System.out.println(
            "Device deleted: " + deviceId
        );
    }
}
