package com.contractoros.modules.portal.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.modules.bill.dto.BillResponse;
import com.contractoros.modules.bill.mapper.BillMapper;
import com.contractoros.modules.bill.repository.BillRepository;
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
import com.contractoros.modules.projectpayment.dto.ProjectPaymentResponse;
import com.contractoros.modules.projectpayment.entity.ProjectPaymentType;
import com.contractoros.modules.projectpayment.mapper.ProjectPaymentMapper;
import com.contractoros.modules.projectpayment.repository.ProjectPaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientPortalService {

    private final PortalContextService portalContextService;
    private final ProjectParticipantRepository participantRepository;
    private final ProjectMapper projectMapper;
    private final WorkProgressRepository progressRepository;
    private final BillRepository billRepository;
    private final BillMapper billMapper;
    private final ProjectPaymentRepository paymentRepository;
    private final ProjectPaymentMapper paymentMapper;
    private final WorkProgressMapper progressMapper;
    private final ProjectDocumentRepository documentRepository;
    private final ProjectDocumentMapper documentMapper;

    public ClientPortalService(
            PortalContextService portalContextService,
            ProjectParticipantRepository participantRepository,
            ProjectMapper projectMapper,
            WorkProgressRepository progressRepository,
            BillRepository billRepository,
            BillMapper billMapper,
            ProjectPaymentRepository paymentRepository,
            ProjectPaymentMapper paymentMapper,
            WorkProgressMapper progressMapper,
            ProjectDocumentRepository documentRepository,
            ProjectDocumentMapper documentMapper
    ) {
        this.portalContextService = portalContextService;
        this.participantRepository = participantRepository;
        this.projectMapper = projectMapper;
        this.progressRepository = progressRepository;
        this.billRepository = billRepository;
        this.billMapper = billMapper;
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
        this.progressMapper = progressMapper;
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
    }

    @Transactional(readOnly = true)
    public List<PortalProjectListItemResponse> getProjects() {
        Long personId = requirePersonId();
        return participantRepository
                .findByPersonIdAndParticipantTypeOrderByCreatedAtDesc(personId, ParticipantType.CLIENT)
                .stream()
                .map(participant -> toListItem(participant.getProject()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PortalProjectSummaryResponse getProjectSummary(Long projectId) {
        Long personId = requirePersonId();
        portalContextService.verifyPersonParticipates(personId, projectId, ParticipantType.CLIENT);
        Project project = findProjectFromParticipation(personId, projectId);
        return toSummary(project);
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBills(Long projectId) {
        verifyClientAccess(projectId);
        return billRepository.findByProjectIdOrderByBillDateDescCreatedAtDesc(projectId).stream()
                .map(billMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectPaymentResponse> getPayments(Long projectId) {
        verifyClientAccess(projectId);
        return paymentRepository
                .findByProjectIdAndPaymentTypeOrderByPaymentDateDescCreatedAtDesc(projectId, ProjectPaymentType.CLIENT)
                .stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkProgressResponse> getProgress(Long projectId) {
        verifyClientAccess(projectId);
        return progressRepository.findByProjectIdOrderByReportedDateDescCreatedAtDesc(projectId).stream()
                .map(progressMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectDocumentResponse> getDocuments(Long projectId) {
        verifyClientAccess(projectId);
        return documentRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    private void verifyClientAccess(Long projectId) {
        Long personId = requirePersonId();
        portalContextService.verifyPersonParticipates(personId, projectId, ParticipantType.CLIENT);
    }

    private Long requirePersonId() {
        PortalProfile profile = portalContextService.requirePortalType(PortalType.CLIENT);
        if (profile.getPerson() == null) {
            throw new ApiException("Client portal profile is incomplete", HttpStatus.FORBIDDEN);
        }
        return profile.getPerson().getId();
    }

    private Project findProjectFromParticipation(Long personId, Long projectId) {
        return participantRepository
                .findByPersonIdAndParticipantTypeOrderByCreatedAtDesc(personId, ParticipantType.CLIENT)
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
