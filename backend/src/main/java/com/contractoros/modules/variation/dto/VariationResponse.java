package com.contractoros.modules.variation.dto;

import com.contractoros.modules.variation.entity.VariationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record VariationResponse(
        Long id,
        Long projectId,
        VariationType variationType,
        String title,
        String description,
        BigDecimal amount,
        LocalDate effectiveDate,
        String notes,
        Instant createdAt
) {
}
