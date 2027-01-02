package com.fogsense.registry.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.HashMap;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @Column(name = "device_id", length = 64)
    private String deviceId;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //Multiple devices can reference a single device type 
    @JoinColumn(
        name = "device_type_id",
        nullable = false
    )
    private DeviceType deviceType;

    @Column(
        name = "encrypted_token",
        nullable = false,
        columnDefinition = "text"
    )
    private String encryptedToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceStatus status;

    @Column(name = "boot_id")
    private String bootId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        nullable = false,
        columnDefinition = "jsonb"
    )
    private Map<String, Object> state;

    @Column(nullable = false)
    private Instant createdAt;
    private Instant lastSeen;
    private Instant lastStatusEventAt;
    private Instant lastStateEventAt;


    protected Device() {
    }


    public Device(
            String deviceId,
            String name,
            DeviceType deviceType,
            String encryptedToken) {

        this.deviceId = deviceId;
        this.name = name;
        this.deviceType = deviceType;
        this.encryptedToken = encryptedToken;
        this.status = DeviceStatus.OFFLINE;
        this.state = new HashMap<>();
        this.createdAt = Instant.now();
        this.lastSeen = null;
        this.bootId = null;
    }


    public String getDeviceId() {

        return deviceId;
    }

    public String getName() {

        return name;
    }

    public DeviceType getDeviceType() {

        return deviceType;
    }

    public String getEncryptedToken() {

        return encryptedToken;
    }

    public DeviceStatus getStatus() {

        return status;
    }

    public String getBootId() {

        return bootId;
    }

    public Map<String, Object> getState() {

        return new HashMap<>(state);
    }

    public Instant getCreatedAt() {

        return createdAt;
    }

    public Instant getLastSeen() {

        return lastSeen;
    }


    public void rename(String name) {

        this.name = name;
    }



public void updateStatus(
        DeviceStatus status,
        String bootId,
        Instant timestamp) {

    if (lastStatusEventAt != null &&
        timestamp.isBefore(lastStatusEventAt)) {

        return;
    }

    this.status = status;

    this.bootId = bootId;

    this.lastStatusEventAt = timestamp;

    updateLastSeen(timestamp);
}


public void updateState( //We update the device state only if the new event timestamp is later than the last processed state event timestamp. This prevents processing out-of-order events that could lead to inconsistent state.
        Map<String, Object> state,
        String bootId,
        Instant timestamp) {

    if (lastStateEventAt != null &&
        timestamp.isBefore(lastStateEventAt)) {

        return;
    }

    this.state = new HashMap<>(state);
    this.lastStateEventAt = timestamp;

    updateLastSeen(timestamp);
}


private void updateLastSeen(Instant timestamp) {//We update the lastSeen timestamp only if the new timestamp is later than the current lastSeen. This ensures that we always have the most recent activity time for the device.

    if (this.lastSeen == null ||
        timestamp.isAfter(this.lastSeen)) {
        this.lastSeen = timestamp;
    }
}

}
