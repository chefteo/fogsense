
package com.fogsense.registry.repository;

import com.fogsense.registry.entity.DiscoveredDevice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DiscoveredDeviceRepository
        extends JpaRepository<DiscoveredDevice, String> {

    List<DiscoveredDevice>
        findAllByOrderByLastSeenDesc();

    @Query("""
        SELECT d
        FROM DiscoveredDevice d
        WHERE NOT EXISTS (
            SELECT a.deviceId
            FROM Device a
            WHERE a.deviceId = d.deviceId
        )
        ORDER BY d.lastSeen DESC
        """) //We use a JPQL query to find all discovered devices that do not have a corresponding entry in the Device table, indicating they are unclaimed.
    List<DiscoveredDevice> findUnclaimedDevices();
}

