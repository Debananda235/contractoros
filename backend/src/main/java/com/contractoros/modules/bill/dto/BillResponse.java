package com.contractoros.modules.bill.dto;

import com.contractoros.modules.bill.entity.BillCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record BillResponse(
        Long id,
        Long projectId,
        String billNumber,
        BillCategory category,
        BigDecimal amount,
        LocalDate billDate,
        String notes,
        String fileName,
        String filePath,
        String fileType,
        Instant createdAt
) {
}
