package com.contractoros.modules.project.controller;



import com.contractoros.common.dto.ApiResponse;

import com.contractoros.modules.project.dto.CreateProjectStatusRequest;

import com.contractoros.modules.project.dto.ProjectStatusResponse;

import com.contractoros.modules.project.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;



import java.util.List;



@RestController

@RequestMapping("/api/project-statuses")

public class ProjectStatusController {



    private final ProjectService projectService;



    public ProjectStatusController(ProjectService projectService) {

        this.projectService = projectService;

    }



    @GetMapping

    public ApiResponse<List<ProjectStatusResponse>> getStatuses() {

        return ApiResponse.ok(projectService.getStatuses());

    }



    @PostMapping

    @ResponseStatus(HttpStatus.CREATED)

    public ApiResponse<ProjectStatusResponse> createStatus(@Valid @RequestBody CreateProjectStatusRequest request) {

        return ApiResponse.ok("Status created", projectService.createStatus(request));

    }

}


