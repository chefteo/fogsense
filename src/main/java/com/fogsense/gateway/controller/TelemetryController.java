package com.fogsense.gateway.controller;

import com.fogsense.gateway.dto.TelemetryBatch;
import com.fogsense.gateway.service.TelemetryService;
import com.fogsense.gateway.service.TelemetryResult;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices")
public class TelemetryController {

    private final TelemetryService telemetryService;

    public TelemetryController(
            TelemetryService telemetryService) {

        this.telemetryService = telemetryService;
    }

    @PostMapping("/{deviceId}/telemetry")
    public ResponseEntity<Void> receiveTelemetry(

            @PathVariable("deviceId") String deviceId,

            @RequestHeader(
                value = "X-Device-Token",
                required = false
            ) String token,

            @Valid @RequestBody TelemetryBatch batch) {

        TelemetryResult result =
            telemetryService.receiveTelemetry(
                deviceId,
                batch,
                token
            );

        return switch (result) {

            case ACCEPTED,DUPLICATE ->
                ResponseEntity.ok().build();

            case INVALID_PAYLOAD ->
                ResponseEntity.badRequest().build();

            case INVALID_TOKEN ->
                ResponseEntity.status(403).build();

            case NOT_REGISTERED ->
                ResponseEntity.notFound().build();
        };
    }
}
