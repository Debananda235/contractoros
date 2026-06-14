package com.contractoros.modules.progress.controller;

import com.contractoros.common.dto.ApiResponse;
import com.contractoros.modules.progress.dto.CreateWorkProgressRequest;
import com.contractoros.modules.progress.dto.WorkProgressResponse;
import com.contractoros.modules.progress.service.WorkProgressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/progress")
public class WorkProgressController {

    private final WorkProgressService progressService;

    public WorkProgressController(WorkProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping
    public ApiResponse<List<WorkProgressResponse>> getProgress(@PathVariable Long projectId) {
        return ApiResponse.ok(progressService.getProgressEntries(projectId));
    }

    @GetMapping("/latest")
    public ApiResponse<Integer> getLatestProgressPercent(@PathVariable Long projectId) {
        return ApiResponse.ok(progressService.getLatestProgressPercent(projectId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkProgressResponse> createProgress(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateWorkProgressRequest request
    ) {
        return ApiResponse.ok("Progress recorded", progressService.createProgress(projectId, request));
    }
}
