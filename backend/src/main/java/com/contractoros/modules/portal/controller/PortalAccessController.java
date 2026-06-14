package com.contractoros.modules.portal.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.portal.dto.CreatePortalAccessRequest;
import com.contractoros.modules.portal.dto.PortalAccessResponse;
import com.contractoros.modules.portal.service.PortalAccessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class PortalAccessController {

    private final PortalAccessService portalAccessService;

    public PortalAccessController(PortalAccessService portalAccessService) {
        this.portalAccessService = portalAccessService;
    }

    @PostMapping("/api/labourers/{id}/portal-access")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PortalAccessResponse> createLabourPortalAccess(
            @PathVariable Long id,
            @Valid @RequestBody CreatePortalAccessRequest request
    ) {
        return ApiResponse.ok("Portal access created", portalAccessService.createLabourPortalAccess(id, request));
    }

    @GetMapping("/api/labourers/{id}/portal-access")
    public ApiResponse<PortalAccessResponse> getLabourPortalAccess(@PathVariable Long id) {
        return ApiResponse.ok(portalAccessService.getPortalStatusForLabourer(id));
    }

    @DeleteMapping("/api/labourers/{id}/portal-access")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeLabourPortalAccess(@PathVariable Long id) {
        portalAccessService.revokeLabourPortalAccess(id);
    }

    @PostMapping("/api/persons/{id}/portal-access")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PortalAccessResponse> createPersonPortalAccess(
            @PathVariable Long id,
            @Valid @RequestBody CreatePortalAccessRequest request
    ) {
        return ApiResponse.ok("Portal access created", portalAccessService.createPersonPortalAccess(id, request));
    }

    @GetMapping("/api/persons/{id}/portal-access")
    public ApiResponse<PortalAccessResponse> getPersonPortalAccess(@PathVariable Long id) {
        return ApiResponse.ok(portalAccessService.getPortalStatusForPerson(id));
    }

    @DeleteMapping("/api/persons/{id}/portal-access")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokePersonPortalAccess(@PathVariable Long id) {
        portalAccessService.revokePersonPortalAccess(id);
    }
}
