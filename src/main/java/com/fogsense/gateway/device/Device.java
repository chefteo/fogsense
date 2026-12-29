
package com.fogsense.gateway.device;

import com.fogsense.gateway.security.TokenHasher;
import com.fogsense.gateway.deduplication.MessageDeduplicator;
import com.fogsense.gateway.aggregation.MetricRange;

import java.time.Instant;
import java.time.Duration;

import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import java.util.List;

public class Device {

    private final String deviceID;
    private final String tokenHash;
    private final String encryptedToken;

    private final String type;
    private final int version;

    private String bootID;
    private Instant lastSeen;
    private DeviceStatus.Status status;

    private String endpoint;

    private Map<String, Object> info;
    private Map<String, Object> state;

    private final MessageDeduplicator deduplicator =
        new MessageDeduplicator();


    public Device(
            String deviceID,
            String token,
            String encryptedToken,
            String type,
            int version) {

        this(
            deviceID,
            TokenHasher.hash(token),
            encryptedToken,
            type,
            version,
            true
        );
    }


    private Device(
            String deviceID,
            String tokenHash,
            String encryptedToken,
            String type,
            int version,
            boolean alreadyHashed) {

        this.deviceID = deviceID;
        this.tokenHash = tokenHash;
        this.encryptedToken = encryptedToken;

        this.type = type;
        this.version = version;

        this.bootID = null;
        this.lastSeen = null;

        this.status = DeviceStatus.Status.OFFLINE;

        this.endpoint = null;

        this.info = Map.of();
        this.state = Map.of();
    }


    // Restore a previously provisioned device from SQLite

    public static Device fromStoredCredentials(
            String deviceId,
            String tokenHash,
            String encryptedToken,
            String type,
            int version) {

        return new Device(
            deviceId,
            tokenHash,
            encryptedToken,
            type,
            version,
            true
        );
    }



    public String getDeviceId() {

        return deviceID;
    }

    public String getTokenHash() {

        return tokenHash;
    }

    public String getEncryptedToken() {

        return encryptedToken;
    }

    public String getType() {

        return type;
    }

    public int getVersion() {

        return version;
    }


    public boolean matchesToken(String suppliedToken) {

        return TokenHasher.matches(
            suppliedToken,
            this.tokenHash
        );
    }

    public boolean matchesSpecification(
            Map<String, Object> info) {

        if (info == null) {

            return false;
        }

        Object suppliedType = info.get("type");

        Object suppliedVersion = info.get("version");

        return type.equals(suppliedType)

            && (suppliedVersion instanceof Integer ||
                suppliedVersion instanceof Long)

            && ((Number) suppliedVersion).longValue()
                == version;
    }

    public synchronized String getBootId() {

        return bootID;
    }

    public synchronized Instant getLastSeen() {

        return lastSeen;
    }

    public synchronized DeviceStatus.Status getStatus() {

        return status;
    }

    public synchronized String getEndpoint() {

        return endpoint;
    }

    public synchronized Map<String, Object> getInfo() {

        return new HashMap<>(info);
    }

    public synchronized Map<String, Object> getState() {

        return new HashMap<>(state);
    }


    public synchronized void heartbeat(
            String bootID,
            String endpoint,
            Map<String, Object> info,
            Map<String, Object> state,
            DeviceStatus.Status status) {

        if (!Objects.equals(this.bootID, bootID)) {

            deduplicator.reset();

            System.out.println(
                "New boot detected for device: " +
                this.deviceID
            );
        }

        this.bootID = bootID;

        this.endpoint = endpoint;

        this.info = new HashMap<>(info);

        this.state = new HashMap<>(state);

        this.status = status;

        this.lastSeen = Instant.now();
    }

    public synchronized boolean isRegisteredForBoot(
            String suppliedBootID) {

        return this.bootID != null

            && this.bootID.equals(suppliedBootID);
    }

    public synchronized void updateLastSeen() {

        this.lastSeen = Instant.now();
    }


    // Message deduplication

    public synchronized boolean isDuplicate(long seq) {

        return deduplicator.isDuplicate(seq);
    }

    public synchronized void markReceived(long seq) {

        deduplicator.markReceived(seq);
    }

    public synchronized long getLastProcessedSeq() {

        return deduplicator.getLastProcessedSeq();
    }


    public synchronized MetricRange getMetricRange(
            String metricName) {

        Object telemetry = info.get("telemetry");

        if (!(telemetry instanceof List<?> metrics)) {

            return null;
        }

        for (Object entry : metrics) {

            if (!(entry instanceof Map<?, ?> metric)) {

                continue;
            }

            if (!metricName.equals(metric.get("name"))) {

                continue;
            }

            Object min = metric.get("min");

            Object max = metric.get("max");

            if (min instanceof Number minValue &&
                max instanceof Number maxValue) {

                double lower = minValue.doubleValue();

                double upper = maxValue.doubleValue();

                if (Double.isFinite(lower) &&
                    Double.isFinite(upper) &&
                    lower <= upper) {

                    return new MetricRange(
                        lower,
                        upper
                    );
                }
            }
        }

        return null;
    }


    public synchronized void updateState(
            Map<String, Object> newState) {

        this.state = new HashMap<>(newState);

        this.lastSeen = Instant.now();
    }

    public synchronized void updateStatus(
            DeviceStatus.Status newStatus) {

        this.status = newStatus;

        this.lastSeen = Instant.now();
    }


    public synchronized boolean markOfflineIfExpired(
            Instant now,
            Duration timeout) {

        if (this.status == DeviceStatus.Status.OFFLINE) {

            return false;
        }

        if (this.lastSeen == null) {

            return false;
        }

        Duration elapsed =
            Duration.between(this.lastSeen, now);

        if (elapsed.compareTo(timeout) >= 0) {

            this.status = DeviceStatus.Status.OFFLINE;

            return true;
        }

        return false;
    }


    public synchronized boolean markOnlineIfOffline() {

        if (this.status == DeviceStatus.Status.OFFLINE) {

            this.status = DeviceStatus.Status.ONLINE;

            return true;
        }

        return false;
    }
}


