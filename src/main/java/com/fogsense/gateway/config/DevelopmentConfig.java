package com.fogsense.gateway.config;


import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.repository.DeviceRegistry;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;


@Configuration
@Profile("development")
public class DevelopmentConfig {
    
    @Bean
    CommandLineRunner init(DeviceRegistry deviceRegistry) {
        return args -> {
            // Add a sample device until i develop Kafka
            Device device = new Device(
                "sensor-01",
                "test-token-123"
            );
            deviceRegistry.addDevice(device);
        };
    }
}
