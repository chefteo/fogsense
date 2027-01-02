
package com.fogsense.registry.messaging;

import com.fogsense.registry.dto.ProvisioningMessage;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.CompletableFuture;

@Component
public class ProvisioningProducer {

    private final KafkaTemplate<String, String>
        kafkaTemplate;

    private final JsonMapper jsonMapper;


    public ProvisioningProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }


    public CompletableFuture<SendResult<String, String>>
            publishProvisioning( //FIXME: internal message contains the token. Never log the message body. Kafka must remain on a trusted network; the token is not encrypted inside the Kafka record in this implementation.
                ProvisioningMessage message) {

        String json =
            jsonMapper.writeValueAsString(message);

        return kafkaTemplate.send(
            "provisioning",
            message.deviceId(),
            json
        );
    }
}

