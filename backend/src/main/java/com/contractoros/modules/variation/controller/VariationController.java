package com.contractoros.modules.variation.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.variation.dto.CreateVariationRequest;
import com.contractoros.modules.variation.dto.VariationResponse;
import com.contractoros.modules.variation.service.VariationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/variations")
public class VariationController {

    private final VariationService variationService;

    public VariationController(VariationService variationService) {
        this.variationService = variationService;
    }

    @GetMapping
    public ApiResponse<List<VariationResponse>> getVariations(@PathVariable Long projectId) {
        return ApiResponse.ok(variationService.getVariations(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VariationResponse> createVariation(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateVariationRequest request
    ) {
        return ApiResponse.ok("Variation created", variationService.createVariation(projectId, request));
    }
}
