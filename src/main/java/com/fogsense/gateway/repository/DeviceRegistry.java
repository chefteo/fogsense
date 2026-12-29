package com.fogsense.gateway.repository;

import com.fogsense.gateway.device.Device;
import com.fogsense.gateway.dto.StoredDevice;

import org.springframework.stereotype.Repository;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;

import jakarta.annotation.PostConstruct;

import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;
import java.util.List;

@Repository
@DependsOnDatabaseInitialization
public class DeviceRegistry {

    private final Map<String, Device> devices =
        new ConcurrentHashMap<>();

    private final DevicePersistence persistence;

    public DeviceRegistry(DevicePersistence persistence) {
        this.persistence = persistence;
    }

    @PostConstruct
    public void restoreDevices() {

        List<StoredDevice> storedDevices =
            persistence.getAllDevices();

        for (StoredDevice stored : storedDevices) {

            Device device = Device.fromStoredHash(
                stored.deviceId(),
                stored.tokenHash()
            );

            devices.put(device.getDeviceId(), device);
        }

        System.out.println(
            "Restored " + devices.size() +
            " authorized devices from SQLite"
        );
    }

    public Device findDevice(String deviceId) {
        return devices.get(deviceId);
    }

    public boolean containsDevice(String deviceId) {
        return devices.containsKey(deviceId);
    }

    public synchronized boolean provisionDevice(Device device) {

        if (devices.containsKey(device.getDeviceId())) {
            return false;
        }

        boolean inserted = persistence.insertDevice(
            device.getDeviceId(),
            device.getTokenHash()
        );

        if (inserted) {
            devices.put(device.getDeviceId(), device);
        } else {
            // Recover an existing persisted device.
            for (StoredDevice stored : persistence.getAllDevices()) {
                if (stored.deviceId().equals(device.getDeviceId())) {
                    devices.putIfAbsent(
                        stored.deviceId(),
                        Device.fromStoredHash(
                            stored.deviceId(),
                            stored.tokenHash()
                        )
                    );
                    break;
                }
            }
        }

        return inserted;
    }

    public void addDevice(Device device) {
        provisionDevice(device);
    }

    public synchronized void removeDevice(String deviceId) {
        persistence.deleteDevice(deviceId);
        devices.remove(deviceId);
    }

    public int size() {
        return devices.size();
    }

    public Collection<Device> getAllDevices() {

        return List.copyOf(devices.values());
    }
}
