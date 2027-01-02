package com.fogsense.registry.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.HashMap;

@Entity
@Table(name = "discovered_devices")
public class DiscoveredDevice {

    @Id
    @Column(name = "device_id", length = 64)
    private String deviceId;

    @Column(nullable = false)
    private String bootId;

    @Column(nullable = false)
    private String endpoint;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        nullable = false,
        columnDefinition = "jsonb"
    )
    private Map<String, Object> info;

    @Column(nullable = false)
    private Instant firstSeen;

    @Column(nullable = false)
    private Instant lastSeen;


    protected DiscoveredDevice() {
    }


    public DiscoveredDevice(
            String deviceId,
            String bootId,
            String endpoint,
            Map<String, Object> info,
            Instant discoveredAt) {

        this.deviceId = deviceId;
        this.bootId = bootId;
        this.endpoint = endpoint;
        this.info = new HashMap<>(info);
        this.firstSeen = discoveredAt;
        this.lastSeen = discoveredAt;
    }


    public String getDeviceId() {

        return deviceId;
    }

    public String getBootId() {

        return bootId;
    }

    public String getEndpoint() {

        return endpoint;
    }

    public Map<String, Object> getInfo() {

        return new HashMap<>(info);
    }

    public Instant getFirstSeen() {

        return firstSeen;
    }

    public Instant getLastSeen() {

        return lastSeen;
    }


    public void refresh(
            String bootId,
            String endpoint,
            Map<String, Object> info,
            Instant discoveredAt) {

        if (discoveredAt.isBefore(lastSeen)) {

            return;
        }

        this.bootId = bootId;
        this.endpoint = endpoint;
        this.info = new HashMap<>(info);
        this.lastSeen = discoveredAt;
    }
}
