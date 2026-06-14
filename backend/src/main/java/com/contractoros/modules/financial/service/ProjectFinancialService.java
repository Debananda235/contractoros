package com.contractoros.modules.financial.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.bill.repository.BillRepository;
import com.contractoros.modules.expense.repository.ExpenseRepository;
import com.contractoros.modules.financial.dto.FinancialSummaryResponse;
import com.contractoros.modules.labour.repository.LabourAttendanceRepository;
import com.contractoros.modules.material.repository.MaterialRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.projectpayment.entity.ProjectPaymentType;
import com.contractoros.modules.projectpayment.repository.ProjectPaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ProjectFinancialService {

    private final BillRepository billRepository;
    private final ProjectPaymentRepository paymentRepository;
    private final ExpenseRepository expenseRepository;
    private final MaterialRepository materialRepository;
    private final LabourAttendanceRepository attendanceRepository;
    private final ProjectRepository projectRepository;
    private final SecurityUtils securityUtils;

    public ProjectFinancialService(
            BillRepository billRepository,
            ProjectPaymentRepository paymentRepository,
            ExpenseRepository expenseRepository,
            MaterialRepository materialRepository,
            LabourAttendanceRepository attendanceRepository,
            ProjectRepository projectRepository,
            SecurityUtils securityUtils
    ) {
        this.billRepository = billRepository;
        this.paymentRepository = paymentRepository;
        this.expenseRepository = expenseRepository;
        this.materialRepository = materialRepository;
        this.attendanceRepository = attendanceRepository;
        this.projectRepository = projectRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public FinancialSummaryResponse getFinancialSummary(Long projectId) {
        findOwnedProject(projectId);
        return buildFinancialSummary(projectId);
    }

    @Transactional(readOnly = true)
    public FinancialSummaryResponse buildFinancialSummary(Long projectId) {
        BigDecimal totalBilled = billRepository.sumAmountByProjectId(projectId);
        BigDecimal clientPayments = paymentRepository.sumAmountByProjectIdAndPaymentType(
                projectId, ProjectPaymentType.CLIENT
        );
        BigDecimal refunds = paymentRepository.sumAmountByProjectIdAndPaymentType(
                projectId, ProjectPaymentType.REFUND
        );
        BigDecimal adjustments = paymentRepository.sumAmountByProjectIdAndPaymentType(
                projectId, ProjectPaymentType.ADJUSTMENT
        );
        BigDecimal totalReceived = clientPayments.subtract(refunds).add(adjustments);
        BigDecimal totalPayable = paymentRepository.sumAmountByProjectIdAndPaymentType(
                projectId, ProjectPaymentType.SUPPLIER
        );
        BigDecimal outstandingReceivable = totalBilled.subtract(totalReceived);
        BigDecimal totalExpenses = expenseRepository.sumAmountByProjectId(projectId);
        BigDecimal totalMaterialCost = materialRepository.sumContractorCostByProjectId(projectId);
        BigDecimal totalLabourCost = attendanceRepository.sumEarningsByProjectId(projectId);
        BigDecimal netProfit = totalReceived
                .subtract(totalPayable)
                .subtract(totalExpenses)
                .subtract(totalMaterialCost)
                .subtract(totalLabourCost);

        return new FinancialSummaryResponse(
                totalBilled,
                totalReceived,
                totalPayable,
                outstandingReceivable,
                totalExpenses,
                totalMaterialCost,
                totalLabourCost,
                netProfit
        );
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
