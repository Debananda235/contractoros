package com.contractoros.modules.labour.mapper;

import com.contractoros.modules.labour.dto.*;
import com.contractoros.modules.labour.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class LabourMapper {

    public LabourerResponse toResponse(Labourer labourer, BigDecimal outstandingBalance) {
        return new LabourerResponse(
                labourer.getId(),
                labourer.getName(),
                labourer.getPhone(),
                labourer.getAddress(),
                labourer.getWageRate(),
                labourer.getNotes(),
                labourer.getActive(),
                outstandingBalance,
                labourer.getCreatedAt(),
                labourer.getUpdatedAt()
        );
    }

    public LabourerResponse toDetailResponse(
            Labourer labourer,
            BigDecimal outstandingBalance,
            java.util.List<LabourAssignmentResponse> assignments
    ) {
        return new LabourerResponse(
                labourer.getId(),
                labourer.getName(),
                labourer.getPhone(),
                labourer.getAddress(),
                labourer.getWageRate(),
                labourer.getNotes(),
                labourer.getActive(),
                outstandingBalance,
                labourer.getCreatedAt(),
                labourer.getUpdatedAt(),
                assignments
        );
    }

    public LabourAssignmentResponse toAssignmentResponse(LabourAssignment assignment) {
        return new LabourAssignmentResponse(
                assignment.getId(),
                assignment.getProject().getId(),
                assignment.getProject().getName(),
                assignment.getProject().getSiteAddress(),
                assignment.getAssignedAt(),
                assignment.getNotes(),
                assignment.getActive()
        );
    }

    public AttendanceResponse toAttendanceResponse(LabourAttendance attendance) {
        BigDecimal earned = calculateEarned(attendance.getDailyRate(), attendance.getAttendanceType());
        var project = attendance.getProject();
        return new AttendanceResponse(
                attendance.getId(),
                project == null ? null : project.getId(),
                project == null ? null : project.getName(),
                attendance.getAttendanceDate(),
                attendance.getAttendanceType(),
                earned,
                attendance.getNotes(),
                attendance.getCreatedAt(),
                attendance.getUpdatedAt()
        );
    }

    public AdvanceResponse toAdvanceResponse(LabourAdvance advance) {
        Long projectId = advance.getProject() != null ? advance.getProject().getId() : null;
        String projectName = advance.getProject() != null ? advance.getProject().getName() : null;
        return new AdvanceResponse(
                advance.getId(),
                advance.getAmount(),
                advance.getAdvanceDate(),
                projectId,
                projectName,
                advance.getNotes(),
                advance.getCreatedAt()
        );
    }

    public PaymentResponse toPaymentResponse(LabourPayment payment) {
        Long projectId = payment.getProject() != null ? payment.getProject().getId() : null;
        String projectName = payment.getProject() != null ? payment.getProject().getName() : null;
        return new PaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                projectId,
                projectName,
                payment.getNotes(),
                payment.getCreatedAt()
        );
    }

    public BigDecimal calculateEarned(BigDecimal wageRate, AttendanceType type) {
        if (wageRate == null || type == null) {
            return BigDecimal.ZERO;
        }
        return wageRate
                .multiply(BigDecimal.valueOf(type.wageMultiplier()))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
