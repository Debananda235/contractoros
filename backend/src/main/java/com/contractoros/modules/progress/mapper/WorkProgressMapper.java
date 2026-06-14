package com.contractoros.modules.progress.mapper;

import com.contractoros.modules.progress.dto.WorkProgressResponse;
import com.contractoros.modules.progress.entity.WorkProgress;
import org.springframework.stereotype.Component;

@Component
public class WorkProgressMapper {

    public WorkProgressResponse toResponse(WorkProgress progress) {
        return new WorkProgressResponse(
                progress.getId(),
                progress.getProject().getId(),
                progress.getTitle(),
                progress.getDescription(),
                progress.getProgressPercent(),
                progress.getReportedDate(),
                progress.getNotes(),
                progress.getCreatedAt()
        );
    }
}
