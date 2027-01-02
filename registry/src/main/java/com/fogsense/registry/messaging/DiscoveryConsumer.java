
package com.fogsense.registry.messaging;

import com.fogsense.registry.dto.DiscoveryMessage;
import com.fogsense.registry.service.DiscoveryService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class DiscoveryConsumer {

    private final DiscoveryService discoveryService;

    private final JsonMapper jsonMapper;


    public DiscoveryConsumer(
            DiscoveryService discoveryService,
            JsonMapper jsonMapper) {

        this.discoveryService = discoveryService;

        this.jsonMapper = jsonMapper;
    }


    @KafkaListener(topics = "discovery")
    public void consume(String message) {

        DiscoveryMessage discovery;

        try {

            discovery = jsonMapper.readValue(
                message,
                DiscoveryMessage.class
            );

        } catch (RuntimeException exception) {

            System.err.println(
                "Invalid discovery JSON"
            );

            return;
        }

        if (discovery == null ||

            discovery.deviceId() == null ||

            !discovery.deviceId().matches(
                "[A-Za-z0-9_.-]{1,64}"
            ) ||

            discovery.bootId() == null ||

            discovery.bootId().isBlank() ||

            discovery.endpoint() == null ||

            discovery.endpoint().isBlank() ||

            discovery.info() == null ||

            discovery.discoveredAt() == null) {

            System.err.println(
                "Invalid discovery message"
            );

            return;
        }

        discoveryService.processDiscovery(discovery);
    }
}
