package com.contractoros.modules.financial.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.financial.dto.FinancialSummaryResponse;
import com.contractoros.modules.financial.service.ProjectFinancialService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/financial-summary")
public class ProjectFinancialController {

    private final ProjectFinancialService financialService;

    public ProjectFinancialController(ProjectFinancialService financialService) {
        this.financialService = financialService;
    }

    @GetMapping
    public ApiResponse<FinancialSummaryResponse> getFinancialSummary(@PathVariable Long projectId) {
        return ApiResponse.ok(financialService.getFinancialSummary(projectId));
    }
}
