package com.contractoros.modules.variation.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.variation.dto.CreateVariationRequest;
import com.contractoros.modules.variation.dto.VariationResponse;
import com.contractoros.modules.variation.entity.ProjectVariation;
import com.contractoros.modules.variation.mapper.VariationMapper;
import com.contractoros.modules.variation.repository.ProjectVariationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VariationService {

    private final ProjectVariationRepository variationRepository;
    private final ProjectRepository projectRepository;
    private final VariationMapper variationMapper;
    private final SecurityUtils securityUtils;

    public VariationService(
            ProjectVariationRepository variationRepository,
            ProjectRepository projectRepository,
            VariationMapper variationMapper,
            SecurityUtils securityUtils
    ) {
        this.variationRepository = variationRepository;
        this.projectRepository = projectRepository;
        this.variationMapper = variationMapper;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public List<VariationResponse> getVariations(Long projectId) {
        findOwnedProject(projectId);
        return variationRepository.findByProjectIdOrderByEffectiveDateDescCreatedAtDesc(projectId).stream()
                .map(variationMapper::toResponse)
                .toList();
    }

    @Transactional
    public VariationResponse createVariation(Long projectId, CreateVariationRequest request) {
        Project project = findOwnedProject(projectId);

        ProjectVariation variation = new ProjectVariation();
        variation.setProject(project);
        variation.setVariationType(request.getVariationType());
        variation.setTitle(request.getTitle());
        variation.setDescription(request.getDescription());
        variation.setAmount(request.getAmount());
        variation.setEffectiveDate(request.getEffectiveDate());
        variation.setNotes(request.getNotes());

        return variationMapper.toResponse(variationRepository.save(variation));
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
