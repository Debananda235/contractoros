package com.contractoros.modules.document.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.common.storage.FileStorageService;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.document.dto.CreateDocumentRequest;
import com.contractoros.modules.document.dto.ProjectDocumentResponse;
import com.contractoros.modules.document.entity.DocumentType;
import com.contractoros.modules.document.entity.ProjectDocument;
import com.contractoros.modules.document.mapper.ProjectDocumentMapper;
import com.contractoros.modules.document.repository.ProjectDocumentRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.timeline.entity.TimelineEventType;
import com.contractoros.modules.timeline.service.TimelineService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ProjectDocumentService {

    private final ProjectDocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final ProjectDocumentMapper documentMapper;
    private final FileStorageService fileStorageService;
    private final SecurityUtils securityUtils;
    private final TimelineService timelineService;

    public ProjectDocumentService(
            ProjectDocumentRepository documentRepository,
            ProjectRepository projectRepository,
            ProjectDocumentMapper documentMapper,
            FileStorageService fileStorageService,
            SecurityUtils securityUtils,
            TimelineService timelineService
    ) {
        this.documentRepository = documentRepository;
        this.projectRepository = projectRepository;
        this.documentMapper = documentMapper;
        this.fileStorageService = fileStorageService;
        this.securityUtils = securityUtils;
        this.timelineService = timelineService;
    }

    @Transactional(readOnly = true)
    public List<ProjectDocumentResponse> getDocuments(Long projectId) {
        findOwnedProject(projectId);
        return documentRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    @Transactional
    public ProjectDocumentResponse createDocument(Long projectId, CreateDocumentRequest request) {
        User owner = securityUtils.getCurrentUser();
        Project project = findOwnedProject(projectId);

        ProjectDocument document = new ProjectDocument();
        document.setProject(project);
        document.setDocType(request.getDocType() != null ? request.getDocType() : DocumentType.DOCUMENT);
        document.setTitle(request.getTitle());
        document.setCategory(request.getCategory());
        document.setNotes(request.getNotes());

        ProjectDocument saved = documentRepository.save(document);
        recordDocumentEvent(owner, projectId, saved);

        return documentMapper.toResponse(saved);
    }

    @Transactional
    public ProjectDocumentResponse uploadDocument(
            Long projectId,
            MultipartFile file,
            DocumentType docType,
            String title,
            String category,
            String notes
    ) {
        User owner = securityUtils.getCurrentUser();
        Project project = findOwnedProject(projectId);

        FileStorageService.StoredFile storedFile = fileStorageService.store(file, "documents/" + projectId);

        ProjectDocument document = new ProjectDocument();
        document.setProject(project);
        document.setDocType(docType != null ? docType : DocumentType.DOCUMENT);
        document.setTitle(title != null ? title : storedFile.originalName());
        document.setCategory(category);
        document.setNotes(notes);
        document.setFileName(storedFile.originalName());
        document.setFilePath(storedFile.relativePath());
        document.setFileType(storedFile.contentType());

        ProjectDocument saved = documentRepository.save(document);
        recordDocumentEvent(owner, projectId, saved);

        return documentMapper.toResponse(saved);
    }

    private void recordDocumentEvent(User owner, Long projectId, ProjectDocument document) {
        timelineService.recordEvent(
                owner,
                projectId,
                TimelineEventType.DOCUMENT_UPLOADED,
                "Document uploaded",
                document.getTitle(),
                "DOCUMENT",
                document.getId()
        );
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
