package com.contractoros.modules.portal.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.bill.dto.BillResponse;
import com.contractoros.modules.document.dto.ProjectDocumentResponse;
import com.contractoros.modules.portal.dto.PortalProjectListItemResponse;
import com.contractoros.modules.portal.dto.PortalProjectSummaryResponse;
import com.contractoros.modules.portal.service.ClientPortalService;
import com.contractoros.modules.progress.dto.WorkProgressResponse;
import com.contractoros.modules.projectpayment.dto.ProjectPaymentResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/client")
@PreAuthorize("hasRole('CLIENT')")
public class ClientPortalController {

    private final ClientPortalService clientPortalService;

    public ClientPortalController(ClientPortalService clientPortalService) {
        this.clientPortalService = clientPortalService;
    }

    @GetMapping("/projects")
    public ApiResponse<List<PortalProjectListItemResponse>> getProjects() {
        return ApiResponse.ok(clientPortalService.getProjects());
    }

    @GetMapping("/projects/{projectId}")
    public ApiResponse<PortalProjectSummaryResponse> getProject(@PathVariable Long projectId) {
        return ApiResponse.ok(clientPortalService.getProjectSummary(projectId));
    }

    @GetMapping("/projects/{projectId}/bills")
    public ApiResponse<List<BillResponse>> getBills(@PathVariable Long projectId) {
        return ApiResponse.ok(clientPortalService.getBills(projectId));
    }

    @GetMapping("/projects/{projectId}/payments")
    public ApiResponse<List<ProjectPaymentResponse>> getPayments(@PathVariable Long projectId) {
        return ApiResponse.ok(clientPortalService.getPayments(projectId));
    }

    @GetMapping("/projects/{projectId}/progress")
    public ApiResponse<List<WorkProgressResponse>> getProgress(@PathVariable Long projectId) {
        return ApiResponse.ok(clientPortalService.getProgress(projectId));
    }

    @GetMapping("/projects/{projectId}/documents")
    public ApiResponse<List<ProjectDocumentResponse>> getDocuments(@PathVariable Long projectId) {
        return ApiResponse.ok(clientPortalService.getDocuments(projectId));
    }
}
