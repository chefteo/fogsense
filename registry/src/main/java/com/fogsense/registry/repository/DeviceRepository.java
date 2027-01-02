package com.fogsense.registry.repository;

import com.fogsense.registry.entity.Device;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository
        extends JpaRepository<Device, String> {

    List<Device> findByNameContainingIgnoreCase(
        String name
    );
}
