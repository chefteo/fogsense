package com.fogsense.registry.repository;

import com.fogsense.registry.entity.DeviceType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeviceTypeRepository
        extends JpaRepository<DeviceType, Long> {

    Optional<DeviceType> findByTypeAndVersion( // Spring Data JPA will automatically generate the query based on the method name
        String type,
        int version
    );
}
