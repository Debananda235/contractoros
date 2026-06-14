package com.contractoros.modules.progress.dto;

import java.time.Instant;
import java.time.LocalDate;

public record WorkProgressResponse(
        Long id,
        Long projectId,
        String title,
        String description,
        Integer progressPercent,
        LocalDate reportedDate,
        String notes,
        Instant createdAt
) {
}
