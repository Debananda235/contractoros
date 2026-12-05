package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourHisabCorrection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LabourHisabCorrectionRepository extends JpaRepository<LabourHisabCorrection, Long> {
    List<LabourHisabCorrection> findByLabourerIdOrderByAppliedOnAscIdAsc(Long labourerId);

    Optional<LabourHisabCorrection> findByIdAndLabourerId(Long id, Long labourerId);

    boolean existsByLabourerIdAndWorkDate(Long labourerId, LocalDate workDate);

    @Query("""
            SELECT COALESCE(SUM(c.amount), 0) FROM LabourHisabCorrection c
            WHERE c.labourer.id = :labourerId AND c.appliedOn <= COALESCE(:asOf, c.appliedOn)
            """)
    BigDecimal sumThrough(@Param("labourerId") Long labourerId, @Param("asOf") LocalDate asOf);
}
