package com.contractoros.modules.labour.dto;

import java.time.Instant;

public record LabourAssignmentResponse(
        Long id,
        Long projectId,
        String projectName,
        String siteAddress,
        Instant assignedAt,
        String notes,
        Boolean active
) {
}
