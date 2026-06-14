package com.contractoros.modules.material.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.material.dto.CreateMaterialRequest;
import com.contractoros.modules.material.dto.MaterialResponse;
import com.contractoros.modules.material.service.MaterialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/materials")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public ApiResponse<List<MaterialResponse>> getMaterials(@PathVariable Long projectId) {
        return ApiResponse.ok(materialService.getMaterials(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MaterialResponse> createMaterial(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateMaterialRequest request
    ) {
        return ApiResponse.ok("Material created", materialService.createMaterial(projectId, request));
    }
}
