package com.contractoros.modules.labour.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record LabourerResponse(
        Long id,
        String name,
        String phone,
        String address,
        BigDecimal wageRate,
        String notes,
        Boolean active,
        BigDecimal outstandingBalance,
        Instant createdAt,
        Instant updatedAt,
        List<LabourAssignmentResponse> assignments
) {
    public LabourerResponse(
            Long id,
            String name,
            String phone,
            String address,
            BigDecimal wageRate,
            String notes,
            Boolean active,
            BigDecimal outstandingBalance,
            Instant createdAt,
            Instant updatedAt
    ) {
        this(id, name, phone, address, wageRate, notes, active, outstandingBalance, createdAt, updatedAt, List.of());
    }
}
