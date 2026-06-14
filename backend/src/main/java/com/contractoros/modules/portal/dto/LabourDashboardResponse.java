package com.contractoros.modules.portal.dto;

import java.math.BigDecimal;

public record LabourDashboardResponse(
        String name,
        BigDecimal wageRate,
        BigDecimal outstandingAmount,
        int assignedProjectsCount
) {
}
