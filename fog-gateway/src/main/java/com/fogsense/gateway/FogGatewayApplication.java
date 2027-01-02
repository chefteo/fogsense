
package com.fogsense.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FogGatewayApplication {

    public static void main(String[] args) {

        SpringApplication.run(
            FogGatewayApplication.class,
            args
        );
    }
}
