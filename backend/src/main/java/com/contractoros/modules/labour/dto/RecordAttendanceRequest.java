package com.contractoros.modules.labour.dto;

import com.contractoros.modules.labour.entity.AttendanceType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class RecordAttendanceRequest {

    @NotNull
    private Long projectId;

    @NotNull
    private LocalDate attendanceDate;

    @NotNull
    private AttendanceType attendanceType;

    private String notes;

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public AttendanceType getAttendanceType() {
        return attendanceType;
    }

    public void setAttendanceType(AttendanceType attendanceType) {
        this.attendanceType = attendanceType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
