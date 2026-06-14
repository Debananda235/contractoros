package com.contractoros.modules.portal.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.labour.dto.*;
import com.contractoros.modules.portal.dto.LabourDashboardResponse;
import com.contractoros.modules.portal.service.LabourPortalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/labour")
@PreAuthorize("hasRole('LABOUR')")
public class LabourPortalController {

    private final LabourPortalService labourPortalService;

    public LabourPortalController(LabourPortalService labourPortalService) {
        this.labourPortalService = labourPortalService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<LabourDashboardResponse> getDashboard() {
        return ApiResponse.ok(labourPortalService.getDashboard());
    }

    @GetMapping("/assignments")
    public ApiResponse<List<LabourAssignmentResponse>> getAssignments() {
        return ApiResponse.ok(labourPortalService.getAssignments());
    }

    @GetMapping("/attendance")
    public ApiResponse<List<AttendanceResponse>> getAttendance() {
        return ApiResponse.ok(labourPortalService.getAttendance());
    }

    @GetMapping("/advances")
    public ApiResponse<List<AdvanceResponse>> getAdvances() {
        return ApiResponse.ok(labourPortalService.getAdvances());
    }

    @GetMapping("/payments")
    public ApiResponse<List<PaymentResponse>> getPayments() {
        return ApiResponse.ok(labourPortalService.getPayments());
    }

    @GetMapping("/settlement")
    public ApiResponse<SettlementResponse> getSettlement() {
        return ApiResponse.ok(labourPortalService.getSettlement());
    }
}
