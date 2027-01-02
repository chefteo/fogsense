
package com.fogsense.registry.service;

import com.fogsense.registry.repository.SiteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeviceAccessService {

    private final SiteRepository siteRepository;


    public DeviceAccessService(
            SiteRepository siteRepository) {

        this.siteRepository = siteRepository;
    }


    @Transactional(readOnly = true)
    public boolean canAccessDevice(
            String userId,
            String role,
            String deviceId) {

        if ("ADMIN".equals(role)) {

            return true;
        }

        if (!"DEVELOPER".equals(role) &&
            !"USER".equals(role)) {

            return false;
        }

        if (userId == null || userId.isBlank()) {

            return false;
        }

        return siteRepository.hasDeviceAccess(

            userId,

            deviceId
        );
    }


    public void requireDeviceAccess(
            String userId,
            String role,
            String deviceId) {

        if (!canAccessDevice(
                userId,
                role,
                deviceId)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied"
            );
        }
    }


    @Transactional(readOnly = true)
    public List<String> getAccessibleDeviceIds(
            String userId) {

        return siteRepository
            .findAccessibleDeviceIds(userId);
    }


    public void requireAdmin(String role) {

        if (!"ADMIN".equals(role)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Administrator access required"
            );
        }
    }
}

