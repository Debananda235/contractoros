package com.contractoros.modules.expense.dto;

import com.contractoros.modules.labour.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        Long projectId,
        String category,
        String description,
        BigDecimal amount,
        LocalDate expenseDate,
        PaymentMethod paymentMethod,
        String notes,
        Instant createdAt
) {
}
