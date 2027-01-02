package com.fogsense.registry.service;

import com.fogsense.registry.dto.SiteRequest;
import com.fogsense.registry.dto.SiteResponse;

import com.fogsense.registry.entity.Site;
import com.fogsense.registry.entity.Device;

import com.fogsense.registry.repository.SiteRepository;
import com.fogsense.registry.repository.DeviceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SiteService {

    private final SiteRepository siteRepository;

    private final DeviceRepository deviceRepository;


    public SiteService(
            SiteRepository siteRepository,
            DeviceRepository deviceRepository) {

        this.siteRepository = siteRepository;
        this.deviceRepository = deviceRepository;
    }


    @Transactional
    public SiteResponse createSite(
            SiteRequest request) {

        Site site = new Site(

            request.name(),

            request.description()
        );

        return SiteResponse.from(
            siteRepository.save(site)
        );
    }


    @Transactional(readOnly = true)
    public List<SiteResponse> getSites() {

        return siteRepository
            .findAllByOrderByNameAsc()

            .stream()

            .map(SiteResponse::from)

            .toList();
    }


    @Transactional(readOnly = true)
    public SiteResponse getSite(Long siteId) {

        return SiteResponse.from(
            findSite(siteId)
        );
    }


    @Transactional
    public SiteResponse updateSite(
            Long siteId,
            SiteRequest request) {

        Site site = findSiteForUpdate(siteId);

        site.update(
            request.name(),
            request.description()
        );

        return SiteResponse.from(site);
    }


    @Transactional
    public void deleteSite(Long siteId) {

        Site site = findSiteForUpdate(siteId);

        siteRepository.delete(site);
    }


    @Transactional
    public SiteResponse addDevice(
            Long siteId,
            String deviceId) {

        Device device = deviceRepository
            .findByIdForUpdate(deviceId)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Device not found"
                )
            );

        Site site = findSiteForUpdate(siteId);

        site.addDevice(device);

        return SiteResponse.from(site);
    }


    @Transactional
    public SiteResponse removeDevice(
            Long siteId,
            String deviceId) {

        Device device = deviceRepository
            .findByIdForUpdate(deviceId)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Device not found"
                )
            );

        Site site = findSiteForUpdate(siteId);

        site.removeDevice(device);

        return SiteResponse.from(site);
    }


    @Transactional
    public SiteResponse addMember(
            Long siteId,
            String userId) {

        validateUserId(userId);

        Site site = findSiteForUpdate(siteId);

        site.addMember(userId);

        return SiteResponse.from(site);
    }


    @Transactional
    public SiteResponse removeMember(
            Long siteId,
            String userId) {

        Site site = findSiteForUpdate(siteId);

        site.removeMember(userId);

        return SiteResponse.from(site);
    }


    @Transactional(readOnly = true)
    public List<SiteResponse> getUserSites(
            String userId) {

        return siteRepository
            .findSitesByMember(userId)

            .stream()

            .map(SiteResponse::from)

            .toList();
    }


    private Site findSite(Long siteId) {

        return siteRepository.findById(siteId)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Site not found"
                )
            );
    }


    private Site findSiteForUpdate(Long siteId) {

        return siteRepository
            .findByIdForUpdate(siteId)

            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Site not found"
                )
            );
    }


    private void validateUserId(String userId) {

        if (userId == null ||

            userId.isBlank() ||

            userId.length() > 255) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid user ID"
            );
        }
    }
}

