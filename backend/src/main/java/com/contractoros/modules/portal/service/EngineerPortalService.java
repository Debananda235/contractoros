package com.contractoros.modules.portal.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.modules.document.dto.ProjectDocumentResponse;
import com.contractoros.modules.document.mapper.ProjectDocumentMapper;
import com.contractoros.modules.document.repository.ProjectDocumentRepository;
import com.contractoros.modules.participant.entity.ParticipantType;
import com.contractoros.modules.participant.entity.ProjectParticipant;
import com.contractoros.modules.participant.repository.ProjectParticipantRepository;
import com.contractoros.modules.portal.dto.PortalProjectListItemResponse;
import com.contractoros.modules.portal.dto.PortalProjectSummaryResponse;
import com.contractoros.modules.portal.entity.PortalProfile;
import com.contractoros.modules.portal.entity.PortalType;
import com.contractoros.modules.progress.dto.WorkProgressResponse;
import com.contractoros.modules.progress.entity.WorkProgress;
import com.contractoros.modules.progress.mapper.WorkProgressMapper;
import com.contractoros.modules.progress.repository.WorkProgressRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.mapper.ProjectMapper;
import com.contractoros.modules.quotation.dto.QuotationResponse;
import com.contractoros.modules.quotation.mapper.QuotationMapper;
import com.contractoros.modules.quotation.repository.QuotationRepository;
import com.contractoros.modules.variation.dto.VariationResponse;
import com.contractoros.modules.variation.mapper.VariationMapper;
import com.contractoros.modules.variation.repository.ProjectVariationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EngineerPortalService {

    private final PortalContextService portalContextService;
    private final ProjectParticipantRepository participantRepository;
    private final ProjectMapper projectMapper;
    private final WorkProgressRepository progressRepository;
    private final QuotationRepository quotationRepository;
    private final QuotationMapper quotationMapper;
    private final ProjectVariationRepository variationRepository;
    private final VariationMapper variationMapper;
    private final WorkProgressMapper progressMapper;
    private final ProjectDocumentRepository documentRepository;
    private final ProjectDocumentMapper documentMapper;

    public EngineerPortalService(
            PortalContextService portalContextService,
            ProjectParticipantRepository participantRepository,
            ProjectMapper projectMapper,
            WorkProgressRepository progressRepository,
            QuotationRepository quotationRepository,
            QuotationMapper quotationMapper,
            ProjectVariationRepository variationRepository,
            VariationMapper variationMapper,
            WorkProgressMapper progressMapper,
            ProjectDocumentRepository documentRepository,
            ProjectDocumentMapper documentMapper
    ) {
        this.portalContextService = portalContextService;
        this.participantRepository = participantRepository;
        this.projectMapper = projectMapper;
        this.progressRepository = progressRepository;
        this.quotationRepository = quotationRepository;
        this.quotationMapper = quotationMapper;
        this.variationRepository = variationRepository;
        this.variationMapper = variationMapper;
        this.progressMapper = progressMapper;
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
    }

    @Transactional(readOnly = true)
    public List<PortalProjectListItemResponse> getProjects() {
        Long personId = requirePersonId();
        return participantRepository
                .findByPersonIdAndParticipantTypeOrderByCreatedAtDesc(personId, ParticipantType.ENGINEER)
                .stream()
                .map(participant -> toListItem(participant.getProject()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PortalProjectSummaryResponse getProjectSummary(Long projectId) {
        Long personId = requirePersonId();
        portalContextService.verifyPersonParticipates(personId, projectId, ParticipantType.ENGINEER);
        Project project = findProjectFromParticipation(personId, projectId);
        return toSummary(project);
    }

    @Transactional(readOnly = true)
    public List<QuotationResponse> getQuotations(Long projectId) {
        verifyEngineerAccess(projectId);
        return quotationRepository.findByProjectIdOrderByQuotationDateDescVersionDesc(projectId).stream()
                .map(quotationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VariationResponse> getVariations(Long projectId) {
        verifyEngineerAccess(projectId);
        return variationRepository.findByProjectIdOrderByEffectiveDateDescCreatedAtDesc(projectId).stream()
                .map(variationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkProgressResponse> getProgress(Long projectId) {
        verifyEngineerAccess(projectId);
        return progressRepository.findByProjectIdOrderByReportedDateDescCreatedAtDesc(projectId).stream()
                .map(progressMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectDocumentResponse> getDocuments(Long projectId) {
        verifyEngineerAccess(projectId);
        return documentRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    private void verifyEngineerAccess(Long projectId) {
        Long personId = requirePersonId();
        portalContextService.verifyPersonParticipates(personId, projectId, ParticipantType.ENGINEER);
    }

    private Long requirePersonId() {
        PortalProfile profile = portalContextService.requirePortalType(PortalType.ENGINEER);
        if (profile.getPerson() == null) {
            throw new ApiException("Engineer portal profile is incomplete", HttpStatus.FORBIDDEN);
        }
        return profile.getPerson().getId();
    }

    private Project findProjectFromParticipation(Long personId, Long projectId) {
        return participantRepository
                .findByPersonIdAndParticipantTypeOrderByCreatedAtDesc(personId, ParticipantType.ENGINEER)
                .stream()
                .map(ProjectParticipant::getProject)
                .filter(project -> project.getId().equals(projectId))
                .findFirst()
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }

    private PortalProjectListItemResponse toListItem(Project project) {
        return new PortalProjectListItemResponse(
                project.getId(),
                project.getName(),
                project.getSiteAddress(),
                projectMapper.toStatusResponse(project.getStatus()),
                getLatestProgressPercent(project.getId())
        );
    }

    private PortalProjectSummaryResponse toSummary(Project project) {
        return new PortalProjectSummaryResponse(
                project.getId(),
                project.getName(),
                project.getSiteAddress(),
                projectMapper.toStatusResponse(project.getStatus()),
                getLatestProgressPercent(project.getId())
        );
    }

    private Integer getLatestProgressPercent(Long projectId) {
        return progressRepository.findFirstByProjectIdOrderByReportedDateDescCreatedAtDesc(projectId)
                .map(WorkProgress::getProgressPercent)
                .orElse(0);
    }
}
