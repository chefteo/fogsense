
package com.fogsense.registry.controller;

import com.fogsense.registry.dto.SiteRequest;
import com.fogsense.registry.dto.SiteResponse;

import com.fogsense.registry.service.SiteService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/sites")
public class SiteController {

    private final SiteService siteService;


    public SiteController(SiteService siteService) {

        this.siteService = siteService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SiteResponse createSite(
            @Valid @RequestBody SiteRequest request) {

        return siteService.createSite(request);
    }


    @GetMapping
    public List<SiteResponse> getSites() {

        return siteService.getSites();
    }


    @GetMapping("/{siteId}")
    public SiteResponse getSite(
            @PathVariable Long siteId) {

        return siteService.getSite(siteId);
    }


    @PutMapping("/{siteId}")
    public SiteResponse updateSite(

            @PathVariable Long siteId,

            @Valid @RequestBody SiteRequest request) {

        return siteService.updateSite(
            siteId,
            request
        );
    }


    @DeleteMapping("/{siteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSite(
            @PathVariable Long siteId) {

        siteService.deleteSite(siteId);
    }


    @PutMapping("/{siteId}/devices/{deviceId}")
    public SiteResponse addDevice(

            @PathVariable Long siteId,

            @PathVariable String deviceId) {

        return siteService.addDevice(
            siteId,
            deviceId
        );
    }


    @DeleteMapping("/{siteId}/devices/{deviceId}")
    public SiteResponse removeDevice(

            @PathVariable Long siteId,

            @PathVariable String deviceId) {

        return siteService.removeDevice(
            siteId,
            deviceId
        );
    }


    @PutMapping("/{siteId}/members/{userId}")
    public SiteResponse addMember(

            @PathVariable Long siteId,

            @PathVariable String userId) {

        return siteService.addMember(
            siteId,
            userId
        );
    }


    @DeleteMapping("/{siteId}/members/{userId}")
    public SiteResponse removeMember(

            @PathVariable Long siteId,

            @PathVariable String userId) {

        return siteService.removeMember(
            siteId,
            userId
        );
    }
}

