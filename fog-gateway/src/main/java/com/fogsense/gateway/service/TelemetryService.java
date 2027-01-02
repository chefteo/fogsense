
package com.fogsense.gateway.service;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.dto.TelemetryBatch;
import com.fogsense.gateway.dto.TelemetryReading;
import com.fogsense.gateway.repository.DeviceRegistry;
import com.fogsense.gateway.aggregation.AggregationService;
import com.fogsense.gateway.aggregation.MetricRange;
import com.fogsense.gateway.device.DeviceStatus;
import com.fogsense.gateway.dto.DeviceEvent;
import com.fogsense.gateway.messaging.EventPublicationQueue;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TelemetryService {

    private final DeviceRegistry deviceRegistry;
    private final AggregationService aggregationService;
    private final EventPublicationQueue eventPublicationQueue;

public TelemetryService(
        DeviceRegistry deviceRegistry,
        AggregationService aggregationService,
        EventPublicationQueue eventPublicationQueue) {
            
        this.deviceRegistry = deviceRegistry;
        this.aggregationService = aggregationService;
        this.eventPublicationQueue = eventPublicationQueue;
}

    public TelemetryResult receiveTelemetry( 
            String deviceId,
            TelemetryBatch batch,
            String token) {

        if (!deviceId.equals(batch.deviceId())) {

            return TelemetryResult.INVALID_PAYLOAD;
        }

        Device device =
            deviceRegistry.findDevice(deviceId);

        if (device == null) {

            return TelemetryResult.NOT_REGISTERED;
        }

        if (!device.matchesToken(token)) {

            return TelemetryResult.INVALID_TOKEN;
        }

        synchronized (device) {

            if (!device.isRegisteredForBoot(
                    batch.bootId())) {

                return TelemetryResult.NOT_REGISTERED;
            }

            if (device.isDuplicate(batch.seq())) {

                device.updateLastSeen();

                System.out.println(
                    "Duplicate ignored: " + deviceId +
                    " | Seq: " + batch.seq()
                );

                return TelemetryResult.DUPLICATE;
            }

            List<MetricRange> ranges = new ArrayList<>();


            for (TelemetryReading reading :
                    batch.readings()) {

                if (!Double.isFinite(reading.value())) {

                    return TelemetryResult.INVALID_PAYLOAD;
                }

                MetricRange range =
                    device.getMetricRange(reading.metric());

                if (range == null) {

                    return TelemetryResult.INVALID_PAYLOAD;
                }

                ranges.add(range);
            }


            for (int i = 0;
                i < batch.readings().size();
                i++) {

                TelemetryReading reading =
                    batch.readings().get(i);

                aggregationService.addReading(

                    deviceId,

                    batch.bootId(),

                    reading,

                    ranges.get(i)
                );
            }

            device.updateLastSeen();

            device.markReceived(batch.seq());

            if (device.markOnlineIfOffline()) {
            DeviceEvent recoveryEvent = new DeviceEvent(
                device.getDeviceId(),
                device.getBootId(),
                null,
                Instant.now(),
                UUID.randomUUID().toString(),
                "STATUS_CHANGED",
                null,
                "ONLINE",
                "TELEMETRY_RESUMED",
                null
            );

            eventPublicationQueue.enqueue(recoveryEvent);
}

            System.out.println(
                "Telemetry aggregated: " + deviceId +
                " | Seq: " + batch.seq()
            );

            return TelemetryResult.ACCEPTED;
        }
    }
}


