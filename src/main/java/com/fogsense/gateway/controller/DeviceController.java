package com.fogsense.gateway.controller;

import com.fogsense.gateway.dto.DeviceRegistrationRequest;
import com.fogsense.gateway.service.DeviceService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody DeviceRegistrationRequest request,
            @RequestHeader(
                value = "X-Device-Token",
                required = false
            ) String token) {

        boolean accepted =
            deviceService.registerDevice(request, token);

        if (!accepted) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok().build();
    }
}
