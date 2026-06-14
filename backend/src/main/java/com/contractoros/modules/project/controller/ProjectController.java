package com.contractoros.modules.project.controller;



import com.contractoros.common.dto.ApiResponse;

import com.contractoros.modules.project.dto.*;

import com.contractoros.modules.project.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;



import java.util.List;



@RestController

@RequestMapping("/api/projects")

public class ProjectController {



    private final ProjectService projectService;



    public ProjectController(ProjectService projectService) {

        this.projectService = projectService;

    }



    @GetMapping

    public ApiResponse<List<ProjectResponse>> getProjects(@RequestParam(required = false) Long statusId) {

        return ApiResponse.ok(projectService.getProjects(statusId));

    }



    @GetMapping("/{id}")

    public ApiResponse<ProjectResponse> getProject(@PathVariable Long id) {

        return ApiResponse.ok(projectService.getProject(id));

    }



    @PostMapping

    @ResponseStatus(HttpStatus.CREATED)

    public ApiResponse<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {

        return ApiResponse.ok("Project created", projectService.createProject(request));

    }



    @PutMapping("/{id}")

    public ApiResponse<ProjectResponse> updateProject(

            @PathVariable Long id,

            @Valid @RequestBody UpdateProjectRequest request

    ) {

        return ApiResponse.ok("Project updated", projectService.updateProject(id, request));

    }



    @DeleteMapping("/{id}")

    @ResponseStatus(HttpStatus.NO_CONTENT)

    public void deleteProject(@PathVariable Long id) {

        projectService.deleteProject(id);

    }

}


