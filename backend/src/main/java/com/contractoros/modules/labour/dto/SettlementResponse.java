package com.contractoros.modules.labour.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record SettlementResponse(
        Long labourerId,
        String labourerName,
        BigDecimal wageRate,
        BigDecimal totalAttendanceEarnings,
        BigDecimal totalAdvances,
        BigDecimal totalPayments,
        BigDecimal outstandingAmount,
        int totalFullDays,
        int totalHalfDays,
        int totalAbsentDays,
        Instant calculatedAt
) {
}
