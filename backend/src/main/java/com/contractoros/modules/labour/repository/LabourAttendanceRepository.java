package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourAttendance;
import com.contractoros.modules.report.dto.SiteAttendanceReportResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LabourAttendanceRepository extends JpaRepository<LabourAttendance, Long> {

    List<LabourAttendance> findByLabourerIdOrderByAttendanceDateDesc(Long labourerId);

    List<LabourAttendance> findByLabourerIdAndAttendanceDateLessThanEqual(Long labourerId, LocalDate asOf);

    List<LabourAttendance> findByLabourerIdAndAttendanceDateBetweenOrderByAttendanceDateDesc(
            Long labourerId, LocalDate from, LocalDate to);

    Optional<LabourAttendance> findByIdAndLabourerId(Long id, Long labourerId);

    List<LabourAttendance> findByLabourerIdAndAttendanceDate(Long labourerId, LocalDate date);

    @Query("""
            SELECT COALESCE(SUM(
                CASE la.attendanceType
                    WHEN com.contractoros.modules.labour.entity.AttendanceType.FULL_DAY
                        THEN la.dailyRate * 1.0
                    WHEN com.contractoros.modules.labour.entity.AttendanceType.HALF_DAY
                        THEN la.dailyRate * 0.5
                    ELSE 0
                END
            ), 0)
            FROM LabourAttendance la
            WHERE la.project.id = :projectId
            """)
    BigDecimal sumEarningsByProjectId(@Param("projectId") Long projectId);

    @Query("""
            SELECT new com.contractoros.modules.report.dto.SiteAttendanceReportResponse(
                p.id, p.name, COUNT(a.id))
            FROM Project p
            LEFT JOIN LabourAttendance a ON a.project.id = p.id
                AND a.attendanceDate BETWEEN :start AND :end
                AND a.attendanceType IN (
                    com.contractoros.modules.labour.entity.AttendanceType.FULL_DAY,
                    com.contractoros.modules.labour.entity.AttendanceType.HALF_DAY)
            WHERE p.owner.id = :ownerId
            GROUP BY p.id, p.name
            ORDER BY p.name, p.id
            """)
    List<SiteAttendanceReportResponse> countWorkedAttendanceBySite(
            @Param("ownerId") Long ownerId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
