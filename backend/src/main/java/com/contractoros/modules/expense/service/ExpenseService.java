package com.contractoros.modules.expense.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.expense.dto.CreateExpenseRequest;
import com.contractoros.modules.expense.dto.ExpenseResponse;
import com.contractoros.modules.expense.entity.Expense;
import com.contractoros.modules.expense.mapper.ExpenseMapper;
import com.contractoros.modules.expense.repository.ExpenseRepository;
import com.contractoros.modules.labour.entity.PaymentMethod;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.timeline.entity.TimelineEventType;
import com.contractoros.modules.timeline.service.TimelineService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ProjectRepository projectRepository;
    private final ExpenseMapper expenseMapper;
    private final SecurityUtils securityUtils;
    private final TimelineService timelineService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            ProjectRepository projectRepository,
            ExpenseMapper expenseMapper,
            SecurityUtils securityUtils,
            TimelineService timelineService
    ) {
        this.expenseRepository = expenseRepository;
        this.projectRepository = projectRepository;
        this.expenseMapper = expenseMapper;
        this.securityUtils = securityUtils;
        this.timelineService = timelineService;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(Long projectId) {
        findOwnedProject(projectId);
        return expenseRepository.findByProjectIdOrderByExpenseDateDescCreatedAtDesc(projectId).stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    @Transactional
    public ExpenseResponse createExpense(Long projectId, CreateExpenseRequest request) {
        User owner = securityUtils.getCurrentUser();
        Project project = findOwnedProject(projectId);

        Expense expense = new Expense();
        expense.setProject(project);
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setPaymentMethod(
                request.getPaymentMethod() != null ? request.getPaymentMethod() : PaymentMethod.CASH
        );
        expense.setNotes(request.getNotes());

        Expense saved = expenseRepository.save(expense);

        timelineService.recordEvent(
                owner,
                projectId,
                TimelineEventType.EXPENSE_ADDED,
                "Expense recorded",
                request.getDescription() + " — " + request.getAmount(),
                "EXPENSE",
                saved.getId()
        );

        return expenseMapper.toResponse(saved);
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
