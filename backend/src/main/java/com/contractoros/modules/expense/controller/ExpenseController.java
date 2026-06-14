package com.contractoros.modules.expense.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.expense.dto.CreateExpenseRequest;
import com.contractoros.modules.expense.dto.ExpenseResponse;
import com.contractoros.modules.expense.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public ApiResponse<List<ExpenseResponse>> getExpenses(@PathVariable Long projectId) {
        return ApiResponse.ok(expenseService.getExpenses(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ExpenseResponse> createExpense(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateExpenseRequest request
    ) {
        return ApiResponse.ok("Expense created", expenseService.createExpense(projectId, request));
    }
}
