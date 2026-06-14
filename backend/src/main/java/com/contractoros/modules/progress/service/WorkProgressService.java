package com.contractoros.modules.progress.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.progress.dto.CreateWorkProgressRequest;
import com.contractoros.modules.progress.dto.WorkProgressResponse;
import com.contractoros.modules.progress.entity.WorkProgress;
import com.contractoros.modules.progress.mapper.WorkProgressMapper;
import com.contractoros.modules.progress.repository.WorkProgressRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.timeline.entity.TimelineEventType;
import com.contractoros.modules.timeline.service.TimelineService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkProgressService {

    private final WorkProgressRepository progressRepository;
    private final ProjectRepository projectRepository;
    private final WorkProgressMapper progressMapper;
    private final SecurityUtils securityUtils;
    private final TimelineService timelineService;

    public WorkProgressService(
            WorkProgressRepository progressRepository,
            ProjectRepository projectRepository,
            WorkProgressMapper progressMapper,
            SecurityUtils securityUtils,
            TimelineService timelineService
    ) {
        this.progressRepository = progressRepository;
        this.projectRepository = projectRepository;
        this.progressMapper = progressMapper;
        this.securityUtils = securityUtils;
        this.timelineService = timelineService;
    }

    @Transactional(readOnly = true)
    public List<WorkProgressResponse> getProgressEntries(Long projectId) {
        findOwnedProject(projectId);
        return progressRepository.findByProjectIdOrderByReportedDateDescCreatedAtDesc(projectId).stream()
                .map(progressMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Integer getLatestProgressPercent(Long projectId) {
        findOwnedProject(projectId);
        return progressRepository.findFirstByProjectIdOrderByReportedDateDescCreatedAtDesc(projectId)
                .map(WorkProgress::getProgressPercent)
                .orElse(0);
    }

    @Transactional
    public WorkProgressResponse createProgress(Long projectId, CreateWorkProgressRequest request) {
        User owner = securityUtils.getCurrentUser();
        Project project = findOwnedProject(projectId);

        WorkProgress progress = new WorkProgress();
        progress.setProject(project);
        progress.setTitle(request.getTitle());
        progress.setDescription(request.getDescription());
        progress.setProgressPercent(request.getProgressPercent());
        progress.setReportedDate(request.getReportedDate());
        progress.setNotes(request.getNotes());

        WorkProgress saved = progressRepository.save(progress);

        timelineService.recordEvent(
                owner,
                projectId,
                TimelineEventType.PROGRESS_UPDATED,
                "Progress updated",
                request.getTitle() + " — " + request.getProgressPercent() + "%",
                "WORK_PROGRESS",
                saved.getId()
        );

        return progressMapper.toResponse(saved);
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
