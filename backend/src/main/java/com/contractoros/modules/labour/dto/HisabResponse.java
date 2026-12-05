package com.contractoros.modules.labour.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record HisabResponse(
        Long id,
        Long previousHisabId,
        LocalDate startsOn,
        SettlementResponse settlement,
        BigDecimal openingBalance,
        List<Correction> corrections,
        BigDecimal paidAtConfirmation,
        LocalDate paymentDate,
        BigDecimal remainingBalance
) {
    public record Correction(Long id, LocalDate workDate, LocalDate appliedOn, BigDecimal amount, String reason) {}
}
