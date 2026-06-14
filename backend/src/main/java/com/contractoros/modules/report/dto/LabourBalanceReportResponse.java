package com.contractoros.modules.report.dto;

import java.math.BigDecimal;

public record LabourBalanceReportResponse(
        Long labourerId,
        String labourerName,
        BigDecimal outstandingBalance
) {
}
