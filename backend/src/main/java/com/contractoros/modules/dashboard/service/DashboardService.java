package com.contractoros.modules.dashboard.service;

import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.dashboard.dto.DashboardSummaryResponse;
import com.contractoros.modules.financial.service.ProjectFinancialService;
import com.contractoros.modules.labour.dto.LabourerResponse;
import com.contractoros.modules.labour.service.LabourService;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.timeline.dto.TimelineEventResponse;
import com.contractoros.modules.timeline.service.TimelineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final ProjectFinancialService financialService;
    private final LabourService labourService;
    private final TimelineService timelineService;
    private final SecurityUtils securityUtils;

    public DashboardService(
            ProjectRepository projectRepository,
            ProjectFinancialService financialService,
            LabourService labourService,
            TimelineService timelineService,
            SecurityUtils securityUtils
    ) {
        this.projectRepository = projectRepository;
        this.financialService = financialService;
        this.labourService = labourService;
        this.timelineService = timelineService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        User owner = securityUtils.getCurrentUser();
        List<Project> projects = projectRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId());

        long activeProjects = projects.stream()
                .filter(p -> p.getStatus() != null && "Active".equalsIgnoreCase(p.getStatus().getName()))
                .count();

        BigDecimal totalOutstandingReceivable = projects.stream()
                .map(p -> financialService.buildFinancialSummary(p.getId()).outstandingReceivable())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPendingLabourPayments = labourService.getLabourers(null).stream()
                .map(LabourerResponse::outstandingBalance)
                .filter(balance -> balance.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<TimelineEventResponse> recentEvents = timelineService.getRecentTimelineForOwner(5);

        return new DashboardSummaryResponse(
                activeProjects,
                totalOutstandingReceivable,
                totalPendingLabourPayments,
                recentEvents
        );
    }
}
