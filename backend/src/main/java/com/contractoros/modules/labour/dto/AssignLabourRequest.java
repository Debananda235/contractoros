package com.contractoros.modules.labour.dto;

import jakarta.validation.constraints.NotNull;

public class AssignLabourRequest {

    @NotNull
    private Long projectId;

    private String notes;

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
