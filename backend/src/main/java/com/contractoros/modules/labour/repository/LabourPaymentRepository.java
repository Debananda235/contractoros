package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LabourPaymentRepository extends JpaRepository<LabourPayment, Long> {

    List<LabourPayment> findByLabourerIdOrderByPaymentDateDesc(Long labourerId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM LabourPayment p WHERE p.labourer.id = :labourerId")
    BigDecimal sumAmountByLabourerId(@Param("labourerId") Long labourerId);
}
