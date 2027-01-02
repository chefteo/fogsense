
package com.fogsense.gateway.config;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.repository.DeviceRegistry;
import com.fogsense.gateway.security.TokenCipher;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("development")
public class DevelopmentConfig {

    @Bean
    CommandLineRunner init(
            DeviceRegistry deviceRegistry,
            TokenCipher tokenCipher) {

        return args -> {

            String token = "test-token-123";

            Device device = new Device(
            "sensor-01",
            token,
            tokenCipher.encrypt(token),
            "temperature-sensor",

    1
            );

            deviceRegistry.addDevice(device);
        };
    }
}

