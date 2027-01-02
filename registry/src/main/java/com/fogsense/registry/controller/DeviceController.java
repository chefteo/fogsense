package com.fogsense.registry.controller;

import com.fogsense.registry.dto.ClaimDeviceRequest;
import com.fogsense.registry.dto.DeviceResponse;
import com.fogsense.registry.dto.RenameDeviceRequest;
import com.fogsense.registry.service.DeviceRevocationService;
import com.fogsense.registry.service.DeviceService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceRevocationService revocationService;


    public DeviceController(
        DeviceService deviceService,
        DeviceRevocationService revocationService) {

    this.deviceService = deviceService;
    this.revocationService = revocationService;
}


    @PostMapping("/{deviceId}/claim")
    @ResponseStatus(HttpStatus.CREATED)
    public DeviceResponse claimDevice(

            @PathVariable String deviceId,

            @Valid @RequestBody
            ClaimDeviceRequest request) {

        return deviceService.claimDevice(
            deviceId,
            request
        );
    }


    @GetMapping
    public List<DeviceResponse> getDevices() {

        return deviceService.getDevices();
    }


    @GetMapping("/{deviceId}")
    public DeviceResponse getDevice(
            @PathVariable String deviceId) {

        return deviceService.getDevice(deviceId);
    }


    @PatchMapping("/{deviceId}/name")
    public DeviceResponse renameDevice(

            @PathVariable String deviceId,

            @Valid @RequestBody
            RenameDeviceRequest request) {

        return deviceService.renameDevice(
            deviceId,
            request.name()
        );
    }


    @PostMapping("/{deviceId}/provisioning/retry")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retryProvisioning(
            @PathVariable String deviceId) {

        deviceService.retryProvisioning(deviceId);
    }

    @DeleteMapping("/{deviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDevice(
            @PathVariable String deviceId) {

        revocationService.revokeDevice(deviceId);
}
}
