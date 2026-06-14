package com.contractoros.modules.material.dto;

import com.contractoros.modules.material.entity.MaterialResponsibility;

import java.math.BigDecimal;
import java.time.Instant;

public record MaterialResponse(
        Long id,
        Long projectId,
        String name,
        BigDecimal quantity,
        String unit,
        BigDecimal unitCost,
        BigDecimal totalCost,
        MaterialResponsibility responsibility,
        Long supplierPersonId,
        String supplierName,
        String notes,
        Instant createdAt
) {
}
