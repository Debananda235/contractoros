package com.contractoros.modules.labour.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record AdvanceResponse(
        Long id,
        BigDecimal amount,
        LocalDate advanceDate,
        Long projectId,
        String projectName,
        String notes,
        Instant createdAt
) {
}
