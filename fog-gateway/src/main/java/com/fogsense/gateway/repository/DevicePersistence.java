package com.fogsense.gateway.repository;

import com.fogsense.gateway.dto.StoredDevice;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class DevicePersistence {

    private final JdbcTemplate jdbcTemplate;

    public DevicePersistence(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }


    public boolean insertDevice(
            String deviceId,
            String tokenHash,
            String encryptedToken,
            String type,
            int version) {

        String sql = """
            INSERT INTO authorized_devices (
                device_id,
                token_hash,
                encrypted_token,
                device_type,
                device_version,
                provisioned_at
            )
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(device_id) DO NOTHING
            """;

        return jdbcTemplate.update(

            sql,
            deviceId,
            tokenHash,
            encryptedToken,
            type,
            version,
            Instant.now().toString()

        ) == 1;
    }

    public List<StoredDevice> loadDevices() {

        String sql = """
            SELECT
                device_id,
                token_hash,
                encrypted_token,
                device_type,
                device_version,
                provisioned_at
            FROM authorized_devices
            """;

        return jdbcTemplate.query(

            sql,

            (rs, rowNum) -> new StoredDevice(

                rs.getString("device_id"),
                rs.getString("token_hash"),
                rs.getString("encrypted_token"),
                rs.getString("device_type"),
                rs.getObject(
                    "device_version",
                    Integer.class
                ),

                rs.getString("provisioned_at")
            )
        );
    }


    public boolean deleteDevice(String deviceId) {

        String sql = """
            DELETE FROM authorized_devices
            WHERE device_id = ?
            """;

        return jdbcTemplate.update(
            sql,
            deviceId
        ) == 1;
    }
}
