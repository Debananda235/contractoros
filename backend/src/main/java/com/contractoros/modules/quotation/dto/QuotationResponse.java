package com.contractoros.modules.quotation.dto;

import com.contractoros.modules.quotation.entity.QuotationSource;
import com.contractoros.modules.quotation.entity.QuotationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record QuotationResponse(
        Long id,
        Long projectId,
        Integer version,
        LocalDate quotationDate,
        QuotationStatus status,
        BigDecimal amount,
        String remarks,
        QuotationSource source,
        Long parentQuotationId,
        String fileName,
        String filePath,
        String fileType,
        Instant createdAt,
        Instant updatedAt
) {
}
