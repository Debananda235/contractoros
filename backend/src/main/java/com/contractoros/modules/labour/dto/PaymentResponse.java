package com.contractoros.modules.labour.dto;

import com.contractoros.modules.labour.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod,
        Long projectId,
        String projectName,
        String notes,
        Instant createdAt
) {
}
