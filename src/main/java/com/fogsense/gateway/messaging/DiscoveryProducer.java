package com.fogsense.gateway.messaging;

import com.fogsense.gateway.dto.DiscoveryMessage;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class DiscoveryProducer {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public DiscoveryProducer(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publishDiscovery(DiscoveryMessage discoveryMessage){

        String message = jsonMapper.writeValueAsString(discoveryMessage);
        kafkaTemplate.send("discovery", discoveryMessage.deviceId(), message).whenComplete((result,error) -> {

            if(error == null){
                System.out.println(
                    "Discovery published: " +
                    discoveryMessage.deviceId()
                );
            } else {
                System.err.println("Discovery publication failed : " + discoveryMessage.deviceId());
            }
        });
        
    }


}
