
package com.fogsense.registry.service;

import com.fogsense.registry.client.DeviceVerificationClient;

import com.fogsense.registry.dto.ClaimDeviceRequest;
import com.fogsense.registry.dto.DeviceResponse;
import com.fogsense.registry.dto.ProvisioningMessage;

import com.fogsense.registry.entity.Device;
import com.fogsense.registry.entity.DiscoveredDevice;

import com.fogsense.registry.repository.DeviceRepository;
import com.fogsense.registry.repository.DiscoveredDeviceRepository;

import com.fogsense.registry.messaging.ProvisioningProducer;

import com.fogsense.registry.security.TokenCipher;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.List;
import java.nio.charset.StandardCharsets;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;

    private final DiscoveredDeviceRepository discoveredRepository;
    private final DeviceSpecificationValidator validator;
    private final SpecificationExtractor extractor;
    private final DeviceVerificationClient verificationClient;
    private final TokenCipher tokenCipher;
    private final DeviceClaimTransaction claimTransaction;
    private final ProvisioningProducer provisioningProducer;


    public DeviceService(
            DeviceRepository deviceRepository,
            DiscoveredDeviceRepository discoveredRepository,
            DeviceSpecificationValidator validator,
            SpecificationExtractor extractor,
            DeviceVerificationClient verificationClient,
            TokenCipher tokenCipher,
            DeviceClaimTransaction claimTransaction,
            ProvisioningProducer provisioningProducer) {

        this.deviceRepository = deviceRepository;
        this.discoveredRepository = discoveredRepository;
        this.validator = validator;
        this.extractor = extractor;
        this.verificationClient = verificationClient;
        this.tokenCipher = tokenCipher;
        this.claimTransaction = claimTransaction;
        this.provisioningProducer = provisioningProducer;
    }


    public synchronized DeviceResponse claimDevice( //We synchronize this method to prevent concurrent claims for the same device, which could lead to inconsistent state or duplicate entries in the database.
            String deviceId,
            ClaimDeviceRequest request) {

        if (deviceRepository.existsById(deviceId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Device already claimed"
            );
        }

        if (request.token()
                .getBytes(StandardCharsets.UTF_8)
                .length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Token is too long"
            );
        }

        DiscoveredDevice discovered = discoveredRepository.findById(deviceId) //We retrieve the discovered device from the repository to ensure it exists and to get its endpoint for verification.
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Discovered device not found"
                    )
                );

        Map<String, Object> verifiedInfo;

        try {

            verifiedInfo = verificationClient.verify(
                deviceId,
                discovered.getEndpoint(),
                request.token()
            );

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
            );

        } catch (IllegalStateException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Could not verify device"
            );
        }

        try {

            validator.validate(verifiedInfo);

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
            );
        }

        Map<String, Object> specification =
            extractor.extract(verifiedInfo);

        String type = (String) verifiedInfo.get("type");

        int version = ((Number)
            verifiedInfo.get("version")).intValue();

        String encryptedToken =
            tokenCipher.encrypt(request.token());

        DeviceResponse response =
            claimTransaction.claim(

                deviceId,
                request.name(),
                encryptedToken,
                type,
                version,
                specification
            );

        publishProvisioning(
            deviceId,
            request.token(),
            type,
            version
        );

        return response;
    }


    private void publishProvisioning(
            String deviceId,
            String token,
            String type,
            int version) {

        try {

            provisioningProducer.publishProvisioning(

                new ProvisioningMessage(
                    deviceId,
                    token,
                    type,
                    version
                )

            ).get(35, TimeUnit.SECONDS);

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Device saved; provisioning unconfirmed"
            );

        } catch (ExecutionException |
                TimeoutException |
                RuntimeException exception) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Device saved; provisioning unconfirmed"
            );
        }
    }


    @Transactional //We separate the database transaction from the network operations. We don't want to hold a database transaction open while waiting for a physical device or Kafka.
    public void retryProvisioning(String deviceId) { // If PostgreSQL successfully stores the device but Kafka publication fails, the device remains saved. We provide a retry operation that retrieves its encrypted token and republishes provisioning.

        Device device = findDevice(deviceId);
        publishProvisioning(
            deviceId,
            tokenCipher.decrypt(
                device.getEncryptedToken()
            ),

            device.getDeviceType().getType(),
            device.getDeviceType().getVersion()
        );
    }


    @Transactional(readOnly = true)
    public List<DeviceResponse> getDevices() {

        return deviceRepository.findAll()

            .stream()

            .map(DeviceResponse::from)

            .toList();
    }


    @Transactional(readOnly = true)
    public DeviceResponse getDevice(String deviceId) {

        return DeviceResponse.from(
            findDevice(deviceId)
        );
    }


    @Transactional
    public DeviceResponse renameDevice(
            String deviceId,
            String name) {

        Device device = findDevice(deviceId);

        device.rename(name);

        return DeviceResponse.from(device);
    }


    private Device findDevice(String deviceId) {

        return deviceRepository.findById(deviceId)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Device not found"
                )
            );
    }
}
