package com.fogsense.gateway.service;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.dto.DeviceEvent;
import com.fogsense.gateway.repository.DeviceRegistry;
import com.fogsense.gateway.messaging.EventPublicationQueue;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;

@Service
public class DeviceMonitoringService {
    
    private static final Duration MONITORING_INTERVAL = Duration.ofSeconds(90);
    private final DeviceRegistry deviceRegistry;
    private final EventPublicationQueue publicationQueue;

    public DeviceMonitoringService(
            DeviceRegistry deviceRegistry,
            EventPublicationQueue publicationQueue) {

        this.deviceRegistry = deviceRegistry;
        this.publicationQueue = publicationQueue;
    }

    @Scheduled(fixedDelay = 5000)
    public void checkDevices(){

        for(Device device : deviceRegistry.getAllDevices()){ //FIXME: O(N) operation might change to O(1) if we maintain a separate list of devices that are registered for boot

            synchronized (device){

                Instant now = Instant.now();

                boolean expired = device.markOfflineIfExpired(now, MONITORING_INTERVAL);

                if(expired){
                    DeviceEvent event = new DeviceEvent(device.getDeviceId(),
                    device.getBootId(), 
                    null, 
                    now, 
                    UUID.randomUUID().toString(), 
                    "STATUS_CHANGED",
                    null, 
                    "OFFLINE", 
                    "HEARTBEAT_EXPIRED", 
                    null
                );

                publicationQueue.enqueue(event);

                System.out.println("Device " + device.getDeviceId() + " Timeout Detected");
                }
            }        
        }
    }
}

