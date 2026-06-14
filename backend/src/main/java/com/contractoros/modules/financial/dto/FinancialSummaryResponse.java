package com.contractoros.modules.financial.dto;

import java.math.BigDecimal;

public record FinancialSummaryResponse(
        BigDecimal totalBilled,
        BigDecimal totalReceived,
        BigDecimal totalPayable,
        BigDecimal outstandingReceivable,
        BigDecimal totalExpenses,
        BigDecimal totalMaterialCost,
        BigDecimal totalLabourCost,
        BigDecimal netProfit
) {
}
