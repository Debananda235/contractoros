package com.contractoros.modules.timeline.dto;

import com.contractoros.modules.timeline.entity.TimelineEventType;

import java.time.Instant;

public record TimelineEventResponse(
        Long id,
        Long projectId,
        String projectName,
        TimelineEventType eventType,
        String title,
        String description,
        String referenceType,
        Long referenceId,
        Instant createdAt
) {
}
