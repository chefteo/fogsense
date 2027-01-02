
package com.fogsense.registry.dto;

import com.fogsense.registry.entity.Site;
import com.fogsense.registry.entity.Device;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

public record SiteResponse(
    Long id,
    String name,
    String description,
    Instant createdAt,
    Set<String> deviceIds,
    Set<String> memberIds

) {

    public static SiteResponse from(Site site) {

        return new SiteResponse(

            site.getId(),
            site.getName(),
            site.getDescription(),
            site.getCreatedAt(),
            site.getDevices()
                .stream()
                .map(Device::getDeviceId)
                .collect(Collectors.toSet()),
            site.getMembers()
        );
    }
}

