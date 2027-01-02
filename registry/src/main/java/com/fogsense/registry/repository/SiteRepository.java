
package com.fogsense.registry.repository;

import com.fogsense.registry.entity.Site;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SiteRepository
        extends JpaRepository<Site, Long> {

    List<Site> findAllByOrderByNameAsc();


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM Site s
        WHERE s.id = :siteId
        """)
    Optional<Site> findByIdForUpdate(
        @Param("siteId") Long siteId
    );


    @Query("""
        SELECT s
        FROM Site s
        WHERE :userId MEMBER OF s.members
        ORDER BY s.name
        """)
    List<Site> findSitesByMember(
        @Param("userId") String userId
    );


    @Query("""
        SELECT DISTINCT d.deviceId
        FROM Site s
        JOIN s.devices d
        WHERE :userId MEMBER OF s.members
        """)
    List<String> findAccessibleDeviceIds(
        @Param("userId") String userId
    );


    @Query(
        value = """
            SELECT EXISTS (
                SELECT 1
                FROM site_devices sd
                JOIN site_members sm
                    ON sd.site_id = sm.site_id
                WHERE sd.device_id = :deviceId
                AND sm.user_id = :userId
            )
            """,
        nativeQuery = true
    )
    boolean hasDeviceAccess(
        @Param("userId") String userId,
        @Param("deviceId") String deviceId
    );


    @Modifying
    @Query(
        value = """
            DELETE FROM site_devices
            WHERE device_id = :deviceId
            """,
        nativeQuery = true
    )
    int removeDeviceAssignments(
        @Param("deviceId") String deviceId
    );


    @Modifying
    @Query(
        value = """
            DELETE FROM site_members
            WHERE user_id = :userId
            """,
        nativeQuery = true
    )
    int removeUserMemberships(
        @Param("userId") String userId
    );
}

