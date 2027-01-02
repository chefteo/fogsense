
package com.fogsense.registry.repository;

import com.fogsense.registry.entity.DeviceCommand;
import com.fogsense.registry.entity.CommandStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Optional;

public interface DeviceCommandRepository
        extends JpaRepository<DeviceCommand, String> {


    Page<DeviceCommand> findByDeviceIdOrderByCreatedAtDesc(
        String deviceId,
        Pageable pageable
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM DeviceCommand c
        WHERE c.commandId = :commandId
        """)
    Optional<DeviceCommand> findByIdForUpdate(
        @Param("commandId") String commandId
    );


    @Modifying
    @Query("""
        UPDATE DeviceCommand c

        SET c.status = :timeoutStatus,

            c.reason = 'RESULT_TIMEOUT',

            c.message = 'No confirmed result received',

            c.completedAt = :now

        WHERE c.status = :pendingStatus

          AND c.deadline <= :now
        """)
    int expireCommands(

        @Param("pendingStatus")
        CommandStatus pendingStatus,

        @Param("timeoutStatus")
        CommandStatus timeoutStatus,

        @Param("now")
        Instant now
    );
}

