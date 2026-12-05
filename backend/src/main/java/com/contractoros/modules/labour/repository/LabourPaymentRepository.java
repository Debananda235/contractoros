package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface LabourPaymentRepository extends JpaRepository<LabourPayment, Long> {

    List<LabourPayment> findByLabourerIdOrderByPaymentDateDesc(Long labourerId);

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0) FROM LabourPayment p
            WHERE p.labourer.id = :labourerId AND p.paymentDate <= COALESCE(:asOf, p.paymentDate)
            """)
    BigDecimal sumAmountByLabourerId(@Param("labourerId") Long labourerId, @Param("asOf") LocalDate asOf);

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0) FROM LabourPayment p
            WHERE p.labourer.id = :labourerId
              AND p.paymentDate >= COALESCE(:from, p.paymentDate) AND p.paymentDate <= :through
              AND NOT EXISTS (SELECT h.id FROM LabourHisab h WHERE h.payment = p)
            """)
    BigDecimal sumForHisab(@Param("labourerId") Long labourerId, @Param("from") LocalDate from,
                           @Param("through") LocalDate through);
}
