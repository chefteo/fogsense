package com.fogsense.gateway.controller;

import com.fogsense.gateway.dto.DeviceEvent;
import com.fogsense.gateway.service.EventService;
import com.fogsense.gateway.service.EventResult;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices")
public class EventController {
    
    private final EventService eventService;

    public EventController(
            EventService eventService) {

        this.eventService = eventService;
    }

    @PatchMapping("/{deviceId}/events")
    public ResponseEntity<Void> receiveEvent(
            @PathVariable("deviceId") String deviceId,

            @RequestHeader(
                value = "X-Device-Token",
                required = false
            ) String token,

            @Valid @RequestBody DeviceEvent event) {

        EventResult result =
            eventService.receiveEvent(
                deviceId,
                event,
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
