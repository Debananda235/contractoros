package com.contractoros.modules.timeline.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.timeline.dto.TimelineEventResponse;
import com.contractoros.modules.timeline.entity.ActivityTimeline;
import com.contractoros.modules.timeline.entity.TimelineEventType;
import com.contractoros.modules.timeline.mapper.TimelineMapper;
import com.contractoros.modules.timeline.repository.ActivityTimelineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TimelineService {

    private final ActivityTimelineRepository timelineRepository;
    private final ProjectRepository projectRepository;
    private final TimelineMapper timelineMapper;
    private final SecurityUtils securityUtils;

    public TimelineService(
            ActivityTimelineRepository timelineRepository,
            ProjectRepository projectRepository,
            TimelineMapper timelineMapper,
            SecurityUtils securityUtils
    ) {
        this.timelineRepository = timelineRepository;
        this.projectRepository = projectRepository;
        this.timelineMapper = timelineMapper;
        this.securityUtils = securityUtils;
    }

    @Transactional
    public void recordEvent(
            User owner,
            Long projectId,
            TimelineEventType eventType,
            String title,
            String description,
            String referenceType,
            Long referenceId
    ) {
        ActivityTimeline event = new ActivityTimeline();
        event.setOwner(owner);
        event.setEventType(eventType);
        event.setTitle(title);
        event.setDescription(description);
        event.setReferenceType(referenceType);
        event.setReferenceId(referenceId);

        if (projectId != null) {
            projectRepository.findByIdAndOwnerId(projectId, owner.getId())
                    .ifPresent(event::setProject);
        }

        timelineRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<TimelineEventResponse> getProjectTimeline(Long projectId) {
        findOwnedProject(projectId);
        return timelineRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(timelineMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TimelineEventResponse> getRecentTimelineForOwner() {
        User owner = securityUtils.getCurrentUser();
        return timelineRepository.findTop50ByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(timelineMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TimelineEventResponse> getRecentTimelineForOwner(int limit) {
        User owner = securityUtils.getCurrentUser();
        List<ActivityTimeline> events = limit <= 5
                ? timelineRepository.findTop5ByOwnerIdOrderByCreatedAtDesc(owner.getId())
                : timelineRepository.findTop50ByOwnerIdOrderByCreatedAtDesc(owner.getId());

        return events.stream()
                .limit(limit)
                .map(timelineMapper::toResponse)
                .toList();
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
