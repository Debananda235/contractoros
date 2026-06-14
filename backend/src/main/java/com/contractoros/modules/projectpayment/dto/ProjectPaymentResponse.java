package com.contractoros.modules.projectpayment.dto;

import com.contractoros.modules.labour.entity.PaymentMethod;
import com.contractoros.modules.projectpayment.entity.ProjectPaymentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ProjectPaymentResponse(
        Long id,
        Long projectId,
        ProjectPaymentType paymentType,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod,
        Long personId,
        String personName,
        Long billId,
        String billNumber,
        String notes,
        Instant createdAt
) {
}
