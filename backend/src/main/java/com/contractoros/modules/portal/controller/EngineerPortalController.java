package com.contractoros.modules.portal.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.document.dto.ProjectDocumentResponse;
import com.contractoros.modules.portal.dto.PortalProjectListItemResponse;
import com.contractoros.modules.portal.dto.PortalProjectSummaryResponse;
import com.contractoros.modules.portal.service.EngineerPortalService;
import com.contractoros.modules.progress.dto.WorkProgressResponse;
import com.contractoros.modules.quotation.dto.QuotationResponse;
import com.contractoros.modules.variation.dto.VariationResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/engineer")
@PreAuthorize("hasRole('ENGINEER')")
public class EngineerPortalController {

    private final EngineerPortalService engineerPortalService;

    public EngineerPortalController(EngineerPortalService engineerPortalService) {
        this.engineerPortalService = engineerPortalService;
    }

    @GetMapping("/projects")
    public ApiResponse<List<PortalProjectListItemResponse>> getProjects() {
        return ApiResponse.ok(engineerPortalService.getProjects());
    }

    @GetMapping("/projects/{projectId}")
    public ApiResponse<PortalProjectSummaryResponse> getProject(@PathVariable Long projectId) {
        return ApiResponse.ok(engineerPortalService.getProjectSummary(projectId));
    }

    @GetMapping("/projects/{projectId}/quotations")
    public ApiResponse<List<QuotationResponse>> getQuotations(@PathVariable Long projectId) {
        return ApiResponse.ok(engineerPortalService.getQuotations(projectId));
    }

    @GetMapping("/projects/{projectId}/variations")
    public ApiResponse<List<VariationResponse>> getVariations(@PathVariable Long projectId) {
        return ApiResponse.ok(engineerPortalService.getVariations(projectId));
    }

    @GetMapping("/projects/{projectId}/progress")
    public ApiResponse<List<WorkProgressResponse>> getProgress(@PathVariable Long projectId) {
        return ApiResponse.ok(engineerPortalService.getProgress(projectId));
    }

    @GetMapping("/projects/{projectId}/documents")
    public ApiResponse<List<ProjectDocumentResponse>> getDocuments(@PathVariable Long projectId) {
        return ApiResponse.ok(engineerPortalService.getDocuments(projectId));
    }
}
