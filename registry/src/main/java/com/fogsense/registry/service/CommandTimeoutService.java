
package com.fogsense.registry.service;

import com.fogsense.registry.entity.CommandStatus;
import com.fogsense.registry.repository.DeviceCommandRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;

@Service
public class CommandTimeoutService {

    private final DeviceCommandRepository commandRepository;


    public CommandTimeoutService(
            DeviceCommandRepository commandRepository) {

        this.commandRepository = commandRepository;
    }


    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void expireCommands() {

        int expired = commandRepository.expireCommands(

            CommandStatus.PENDING,

            CommandStatus.TIMEOUT,

            Instant.now()
        );

        if (expired > 0) {

            System.out.println(
                "Expired commands: " + expired
            );
        }
    }
}

