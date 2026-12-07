package com.contractoros.modules.report.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.common.exception.ApiException;
import com.contractoros.modules.report.dto.LabourBalanceReportResponse;
import com.contractoros.modules.report.dto.ProjectProfitabilityResponse;
import com.contractoros.modules.report.dto.SiteAttendanceReportResponse;
import com.contractoros.modules.report.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/project-profitability")
    public ApiResponse<List<ProjectProfitabilityResponse>> getProjectProfitability() {
        return ApiResponse.ok(reportService.getProjectProfitability());
    }

    @GetMapping("/labour-balances")
    public ApiResponse<List<LabourBalanceReportResponse>> getLabourBalances() {
        return ApiResponse.ok(reportService.getLabourBalances());
    }

    @GetMapping("/site-attendance")
    public ApiResponse<List<SiteAttendanceReportResponse>> getSiteAttendance(
            @RequestParam(name = "month", defaultValue = "") String month) {
        YearMonth selectedMonth;
        try {
            selectedMonth = YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            throw new ApiException("Choose a valid month in YYYY-MM format", HttpStatus.BAD_REQUEST);
        }
        return ApiResponse.ok(reportService.getSiteAttendance(selectedMonth));
    }
}
