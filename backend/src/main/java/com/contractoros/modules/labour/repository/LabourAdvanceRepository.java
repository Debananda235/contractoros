package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LabourAdvanceRepository extends JpaRepository<LabourAdvance, Long> {

    List<LabourAdvance> findByLabourerIdOrderByAdvanceDateDesc(Long labourerId);

    @Query("SELECT COALESCE(SUM(a.amount), 0) FROM LabourAdvance a WHERE a.labourer.id = :labourerId")
    BigDecimal sumAmountByLabourerId(@Param("labourerId") Long labourerId);
}
