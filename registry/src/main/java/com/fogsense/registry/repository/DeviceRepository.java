
package com.fogsense.registry.repository;

import com.fogsense.registry.entity.Device;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository
        extends JpaRepository<Device, String> {

    List<Device> findByNameContainingIgnoreCase( // Spring Data JPA will automatically generate the query based on the method name
        String name
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM Device d
        WHERE d.deviceId = :deviceId
        """)
    Optional<Device> findByIdForUpdate( // The method acquires a database row lock.
        @Param("deviceId") String deviceId
    );
}

