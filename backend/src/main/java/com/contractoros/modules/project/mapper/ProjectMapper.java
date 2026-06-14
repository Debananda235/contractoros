package com.contractoros.modules.project.mapper;



import com.contractoros.modules.project.dto.ProjectResponse;

import com.contractoros.modules.project.dto.ProjectStatusResponse;

import com.contractoros.modules.project.entity.Project;

import com.contractoros.modules.project.entity.ProjectStatus;

import org.springframework.stereotype.Component;



@Component

public class ProjectMapper {



    public ProjectResponse toResponse(Project project) {

        return new ProjectResponse(

                project.getId(),

                project.getName(),

                project.getSiteAddress(),

                project.getStartDate(),

                project.getEndDate(),

                toStatusResponse(project.getStatus()),

                project.getNotes(),

                project.getCreatedAt(),

                project.getUpdatedAt()

        );

    }



    public ProjectStatusResponse toStatusResponse(ProjectStatus status) {

        return new ProjectStatusResponse(

                status.getId(),

                status.getName(),

                status.getColor(),

                status.getSortOrder(),

                status.getIsSystem()

        );

    }

}


