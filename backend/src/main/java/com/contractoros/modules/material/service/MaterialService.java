package com.contractoros.modules.material.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.material.dto.CreateMaterialRequest;
import com.contractoros.modules.material.dto.MaterialResponse;
import com.contractoros.modules.material.entity.Material;
import com.contractoros.modules.material.entity.MaterialResponsibility;
import com.contractoros.modules.material.mapper.MaterialMapper;
import com.contractoros.modules.material.repository.MaterialRepository;
import com.contractoros.modules.participant.entity.Person;
import com.contractoros.modules.participant.repository.PersonRepository;
import com.contractoros.modules.project.entity.Project;
import com.contractoros.modules.project.repository.ProjectRepository;
import com.contractoros.modules.timeline.entity.TimelineEventType;
import com.contractoros.modules.timeline.service.TimelineService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final ProjectRepository projectRepository;
    private final PersonRepository personRepository;
    private final MaterialMapper materialMapper;
    private final SecurityUtils securityUtils;
    private final TimelineService timelineService;

    public MaterialService(
            MaterialRepository materialRepository,
            ProjectRepository projectRepository,
            PersonRepository personRepository,
            MaterialMapper materialMapper,
            SecurityUtils securityUtils,
            TimelineService timelineService
    ) {
        this.materialRepository = materialRepository;
        this.projectRepository = projectRepository;
        this.personRepository = personRepository;
        this.materialMapper = materialMapper;
        this.securityUtils = securityUtils;
        this.timelineService = timelineService;
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> getMaterials(Long projectId) {
        findOwnedProject(projectId);
        return materialRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(materialMapper::toResponse)
                .toList();
    }

    @Transactional
    public MaterialResponse createMaterial(Long projectId, CreateMaterialRequest request) {
        User owner = securityUtils.getCurrentUser();
        Project project = findOwnedProject(projectId);

        Material material = new Material();
        material.setProject(project);
        material.setName(request.getName());
        material.setQuantity(request.getQuantity());
        material.setUnit(request.getUnit());
        material.setUnitCost(request.getUnitCost());
        material.setTotalCost(resolveTotalCost(request));
        material.setResponsibility(
                request.getResponsibility() != null
                        ? request.getResponsibility()
                        : MaterialResponsibility.CONTRACTOR
        );
        material.setNotes(request.getNotes());

        if (request.getSupplierPersonId() != null) {
            Person supplier = personRepository.findByIdAndOwnerId(request.getSupplierPersonId(), owner.getId())
                    .orElseThrow(() -> new ApiException("Supplier not found", HttpStatus.NOT_FOUND));
            material.setSupplier(supplier);
        }

        Material saved = materialRepository.save(material);

        timelineService.recordEvent(
                owner,
                projectId,
                TimelineEventType.MATERIAL_ADDED,
                "Material added",
                request.getName(),
                "MATERIAL",
                saved.getId()
        );

        return materialMapper.toResponse(saved);
    }

    private BigDecimal resolveTotalCost(CreateMaterialRequest request) {
        if (request.getTotalCost() != null) {
            return request.getTotalCost();
        }
        if (request.getQuantity() != null && request.getUnitCost() != null) {
            return request.getQuantity()
                    .multiply(request.getUnitCost())
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return null;
    }

    private Project findOwnedProject(Long id) {
        User owner = securityUtils.getCurrentUser();
        return projectRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));
    }
}
