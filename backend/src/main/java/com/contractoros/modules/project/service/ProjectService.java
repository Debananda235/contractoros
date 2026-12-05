package com.contractoros.modules.project.service;



import com.contractoros.common.exception.ApiException;

import com.contractoros.common.security.SecurityUtils;

import com.contractoros.modules.auth.entity.User;

import com.contractoros.modules.project.dto.*;

import com.contractoros.modules.project.entity.Project;

import com.contractoros.modules.project.entity.ProjectStatus;

import com.contractoros.modules.project.mapper.ProjectMapper;

import com.contractoros.modules.project.repository.ProjectRepository;

import com.contractoros.modules.project.repository.ProjectStatusRepository;

import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



import java.util.List;



@Service

public class ProjectService {



    private final ProjectRepository projectRepository;

    private final ProjectStatusRepository projectStatusRepository;

    private final ProjectMapper projectMapper;

    private final SecurityUtils securityUtils;



    public ProjectService(

            ProjectRepository projectRepository,

            ProjectStatusRepository projectStatusRepository,

            ProjectMapper projectMapper,

            SecurityUtils securityUtils

    ) {

        this.projectRepository = projectRepository;

        this.projectStatusRepository = projectStatusRepository;

        this.projectMapper = projectMapper;

        this.securityUtils = securityUtils;

    }



    @Transactional(readOnly = true)

    public List<ProjectResponse> getProjects(Long statusId) {

        User owner = securityUtils.getCurrentUser();

        List<Project> projects = statusId != null

                ? projectRepository.findByOwnerIdAndStatusId(owner.getId(), statusId)

                : projectRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId());



        return projects.stream().map(projectMapper::toResponse).toList();

    }



    @Transactional(readOnly = true)

    public ProjectResponse getProject(Long id) {

        Project project = findOwnedProject(id);

        return projectMapper.toResponse(project);

    }



    @Transactional

    public ProjectResponse createProject(CreateProjectRequest request) {

        User owner = securityUtils.getCurrentUser();

        ProjectStatus status = resolveStatus(request.getStatusId(), owner.getId());



        Project project = new Project();

        project.setOwner(owner);

        project.setName(request.getName());

        project.setSiteAddress(request.getSiteAddress());

        project.setStartDate(request.getStartDate());

        project.setEndDate(request.getEndDate());

        project.setStatus(status);

        project.setNotes(request.getNotes());



        return projectMapper.toResponse(projectRepository.save(project));

    }



    @Transactional

    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {

        User owner = securityUtils.getCurrentUser();

        Project project = findOwnedProject(id);



        if (request.getName() != null) {

            project.setName(request.getName());

        }

        if (request.getSiteAddress() != null) {

            project.setSiteAddress(request.getSiteAddress());

        }

        if (request.getStartDate() != null) {

            project.setStartDate(request.getStartDate());

        }

        if (request.getEndDate() != null) {

            project.setEndDate(request.getEndDate());

        }

        if (request.getStatusId() != null) {

            project.setStatus(resolveStatus(request.getStatusId(), owner.getId()));

        }

        if (request.getNotes() != null) {

            project.setNotes(request.getNotes());

        }



        return projectMapper.toResponse(projectRepository.save(project));

    }



    @Transactional

    public void deleteProject(Long id) {

        Project project = findOwnedProject(id);

        if (projectRepository.hasConfirmedAttendance(id)) {
            throw new ApiException("This project has attendance in a confirmed Hisab and cannot be deleted.", HttpStatus.CONFLICT);
        }
        projectRepository.delete(project);

    }



    @Transactional(readOnly = true)

    public List<ProjectStatusResponse> getStatuses() {

        User owner = securityUtils.getCurrentUser();

        return projectStatusRepository.findAvailableForOwner(owner.getId()).stream()

                .map(projectMapper::toStatusResponse)

                .toList();

    }



    @Transactional

    public ProjectStatusResponse createStatus(CreateProjectStatusRequest request) {

        User owner = securityUtils.getCurrentUser();



        projectStatusRepository.findByOwnerIdAndName(owner.getId(), request.getName())

                .ifPresent(s -> {

                    throw new ApiException("Status name already exists", HttpStatus.CONFLICT);

                });



        ProjectStatus status = new ProjectStatus();

        status.setOwner(owner);

        status.setName(request.getName());

        status.setColor(request.getColor());

        status.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 99);

        status.setIsSystem(false);



        return projectMapper.toStatusResponse(projectStatusRepository.save(status));

    }



    private Project findOwnedProject(Long id) {

        User owner = securityUtils.getCurrentUser();

        return projectRepository.findByIdAndOwnerId(id, owner.getId())

                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));

    }



    private ProjectStatus resolveStatus(Long statusId, Long ownerId) {

        return projectStatusRepository.findByIdForOwner(statusId, ownerId)

                .orElseThrow(() -> new ApiException("Invalid project status", HttpStatus.BAD_REQUEST));

    }

}


