package com.contractoros.modules.report.dto;

import java.math.BigDecimal;

public record ProjectProfitabilityResponse(
        Long projectId,
        String projectName,
        BigDecimal totalReceived,
        BigDecimal totalPayable,
        BigDecimal totalExpenses,
        BigDecimal totalMaterialCost,
        BigDecimal totalLabourCost,
        BigDecimal netProfit
) {
}
