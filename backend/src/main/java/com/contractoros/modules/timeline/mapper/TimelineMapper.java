package com.contractoros.modules.timeline.mapper;

import com.contractoros.modules.timeline.dto.TimelineEventResponse;
import com.contractoros.modules.timeline.entity.ActivityTimeline;
import org.springframework.stereotype.Component;

@Component
public class TimelineMapper {

    public TimelineEventResponse toResponse(ActivityTimeline event) {
        Long projectId = event.getProject() != null ? event.getProject().getId() : null;
        String projectName = event.getProject() != null ? event.getProject().getName() : null;

        return new TimelineEventResponse(
                event.getId(),
                projectId,
                projectName,
                event.getEventType(),
                event.getTitle(),
                event.getDescription(),
                event.getReferenceType(),
                event.getReferenceId(),
                event.getCreatedAt()
        );
    }
}
