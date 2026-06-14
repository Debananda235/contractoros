package com.contractoros.modules.labour.dto;

import com.contractoros.modules.labour.entity.AttendanceType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record AttendanceResponse(
        Long id,
        Long projectId,
        String projectName,
        LocalDate attendanceDate,
        AttendanceType attendanceType,
        BigDecimal earnedAmount,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
