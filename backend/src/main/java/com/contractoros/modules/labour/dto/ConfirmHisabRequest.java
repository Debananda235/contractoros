package com.contractoros.modules.labour.dto;

import com.contractoros.modules.labour.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConfirmHisabRequest(
        @NotNull LocalDate through,
        Long previousHisabId,
        @NotNull BigDecimal expectedAmountDue,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal paidAmount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod
) {}
