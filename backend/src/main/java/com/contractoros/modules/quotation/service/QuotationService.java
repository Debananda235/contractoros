package com.contractoros.modules.quotation.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.common.storage.FileStorageService;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.quotation.dto.CreateQuotationRequest;
import com.contractoros.modules.quotation.dto.QuotationResponse;
import com.contractoros.modules.quotation.dto.UpdateQuotationStatusRequest;
import com.contractoros.modules.quotation.entity.Quotation;
import com.contractoros.modules.quotation.entity.QuotationSource;
import com.contractoros.modules.quotation.entity.QuotationStatus;
import com.contractoros.modules.quotation.mapper.QuotationMapper;
import com.contractoros.modules.quotation.repository.QuotationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class QuotationService {

    private final QuotationRepository quotationRepository;
    private final ProjectRepository projectRepository;
    private final QuotationMapper quotationMapper;
    private final FileStorageService fileStorageService;
    private final SecurityUtils securityUtils;

    public QuotationService(
            QuotationRepository quotationRepository,
            ProjectRepository projectRepository,
            QuotationMapper quotationMapper,
            FileStorageService fileStorageService,
            SecurityUtils securityUtils
    ) {
        this.quotationRepository = quotationRepository;
        this.projectRepository = projectRepository;
        this.quotationMapper = quotationMapper;
        this.fileStorageService = fileStorageService;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<QuotationResponse> getQuotations(Long projectId) {
        findOwnedProject(projectId);
        return quotationRepository.findByProjectIdOrderByQuotationDateDescVersionDesc(projectId).stream()
                .map(quotationMapper::toResponse)
                .toList();
    }

    @Transactional
    public QuotationResponse createQuotation(Long projectId, CreateQuotationRequest request) {
        Project project = findOwnedProject(projectId);

        Quotation quotation = new Quotation();
        quotation.setProject(project);
        quotation.setVersion(1);
        quotation.setQuotationDate(request.getQuotationDate());
        quotation.setAmount(request.getAmount());
        quotation.setRemarks(request.getRemarks());
        quotation.setStatus(QuotationStatus.DRAFT);
        quotation.setSource(QuotationSource.CREATED);

        return quotationMapper.toResponse(quotationRepository.save(quotation));
    }

    @Transactional
    public QuotationResponse uploadQuotation(
            Long projectId,
            MultipartFile file,
            LocalDate quotationDate,
            BigDecimal amount,
            String remarks
    ) {
        Project project = findOwnedProject(projectId);

        FileStorageService.StoredFile storedFile = fileStorageService.store(file, "quotations/" + projectId);

        Quotation quotation = new Quotation();
        quotation.setProject(project);
        quotation.setVersion(1);
        quotation.setQuotationDate(quotationDate != null ? quotationDate : LocalDate.now());
        quotation.setAmount(amount);
        quotation.setRemarks(remarks);
        quotation.setStatus(QuotationStatus.DRAFT);
        quotation.setSource(QuotationSource.UPLOADED);
        quotation.setFileName(storedFile.originalName());
        quotation.setFilePath(storedFile.relativePath());
        quotation.setFileType(storedFile.contentType());

        return quotationMapper.toResponse(quotationRepository.save(quotation));
    }

    @Transactional
    public QuotationResponse updateStatus(Long projectId, Long id, UpdateQuotationStatusRequest request) {
        findOwnedProject(projectId);
        Quotation quotation = findProjectQuotation(projectId, id);
        quotation.setStatus(request.getStatus());
        return quotationMapper.toResponse(quotationRepository.save(quotation));
    }

    @Transactional
    public QuotationResponse reviseQuotation(Long projectId, Long id) {
        findOwnedProject(projectId);
        Quotation parent = findProjectQuotation(projectId, id);

        if (parent.getStatus() == QuotationStatus.REVISED) {
            throw new ApiException("Quotation has already been revised", HttpStatus.BAD_REQUEST);
        }

        parent.setStatus(QuotationStatus.REVISED);
        quotationRepository.save(parent);

        Quotation revision = new Quotation();
        revision.setProject(parent.getProject());
        revision.setVersion(parent.getVersion() + 1);
        revision.setQuotationDate(parent.getQuotationDate());
        revision.setAmount(parent.getAmount());
        revision.setRemarks(parent.getRemarks());
        revision.setStatus(QuotationStatus.DRAFT);
        revision.setSource(parent.getSource());
        revision.setParentQuotation(parent);
        revision.setFileName(parent.getFileName());
        revision.setFilePath(parent.getFilePath());
        revision.setFileType(parent.getFileType());

        return quotationMapper.toResponse(quotationRepository.save(revision));
    }

    private Quotation findProjectQuotation(Long projectId, Long id) {
        return quotationRepository.findByIdAndProjectId(id, projectId)
                .orElseThrow(() -> new ApiException("Quotation not found", HttpStatus.NOT_FOUND));
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
