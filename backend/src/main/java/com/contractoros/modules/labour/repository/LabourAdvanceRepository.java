package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LabourAdvanceRepository extends JpaRepository<LabourAdvance, Long> {

    List<LabourAdvance> findByLabourerIdOrderByAdvanceDateDesc(Long labourerId);

    Optional<LabourAdvance> findByIdAndLabourerId(Long id, Long labourerId);

    Optional<LabourAdvance> findByLabourerIdAndRequestId(Long labourerId, String requestId);

    @Query("""
            SELECT COALESCE(SUM(a.amount), 0) FROM LabourAdvance a
            WHERE a.labourer.id = :labourerId
              AND a.advanceDate >= COALESCE(:from, a.advanceDate) AND a.advanceDate <= COALESCE(:asOf, a.advanceDate)
            """)
    BigDecimal sumAmountByLabourerId(@Param("labourerId") Long labourerId, @Param("from") LocalDate from, @Param("asOf") LocalDate asOf);
}
