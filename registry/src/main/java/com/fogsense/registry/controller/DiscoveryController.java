package com.fogsense.registry.controller;

import com.fogsense.registry.dto.DiscoveredDeviceResponse;
import com.fogsense.registry.service.DiscoveryService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DiscoveryController {

    private final DiscoveryService discoveryService;


    public DiscoveryController(
            DiscoveryService discoveryService) {

        this.discoveryService = discoveryService;
    }


    @GetMapping("/discovered")
    public List<DiscoveredDeviceResponse>
            getDiscoveredDevices() {

        return discoveryService
            .getDiscoveredDevices()
            .stream()
            .map(DiscoveredDeviceResponse::from)
            .toList();
    }
}

