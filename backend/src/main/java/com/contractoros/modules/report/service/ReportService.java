package com.contractoros.modules.report.service;

import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.financial.dto.FinancialSummaryResponse;
import com.contractoros.modules.financial.service.ProjectFinancialService;
import com.contractoros.modules.labour.dto.LabourerResponse;
import com.contractoros.modules.labour.repository.LabourAttendanceRepository;
import com.contractoros.modules.labour.service.LabourService;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.report.dto.LabourBalanceReportResponse;
import com.contractoros.modules.report.dto.ProjectProfitabilityResponse;
import com.contractoros.modules.report.dto.SiteAttendanceReportResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Service
public class ReportService {

    private final ProjectRepository projectRepository;
    private final ProjectFinancialService financialService;
    private final LabourService labourService;
    private final LabourAttendanceRepository attendanceRepository;
    private final SecurityUtils securityUtils;

    public ReportService(
            ProjectRepository projectRepository,
            ProjectFinancialService financialService,
            LabourService labourService,
            LabourAttendanceRepository attendanceRepository,
            SecurityUtils securityUtils
    ) {
        this.projectRepository = projectRepository;
        this.financialService = financialService;
        this.labourService = labourService;
        this.attendanceRepository = attendanceRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<ProjectProfitabilityResponse> getProjectProfitability() {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(this::toProfitabilityResponse)
                .sorted(Comparator.comparing(ProjectProfitabilityResponse::netProfit).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SiteAttendanceReportResponse> getSiteAttendance(YearMonth month) {
        return attendanceRepository.countWorkedAttendanceBySite(
                securityUtils.getCurrentUser().getId(), month.atDay(1), month.atEndOfMonth());
    }

    @Transactional(readOnly = true)
    public List<LabourBalanceReportResponse> getLabourBalances() {
        return labourService.getLabourers(null).stream()
                .filter(l -> l.outstandingBalance().compareTo(BigDecimal.ZERO) > 0)
                .map(this::toLabourBalanceResponse)
                .sorted(Comparator.comparing(LabourBalanceReportResponse::outstandingBalance).reversed())
                .toList();
    }

    private ProjectProfitabilityResponse toProfitabilityResponse(Project project) {
        FinancialSummaryResponse summary = financialService.buildFinancialSummary(project.getId());
        return new ProjectProfitabilityResponse(
                project.getId(),
                project.getName(),
                summary.totalReceived(),
                summary.totalPayable(),
                summary.totalExpenses(),
                summary.totalMaterialCost(),
                summary.totalLabourCost(),
                summary.netProfit()
        );
    }

    private LabourBalanceReportResponse toLabourBalanceResponse(LabourerResponse labourer) {
        return new LabourBalanceReportResponse(
                labourer.id(),
                labourer.name(),
                labourer.outstandingBalance()
        );
    }
}
