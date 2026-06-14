package com.contractoros.modules.projectpayment.repository;

import com.contractoros.modules.projectpayment.entity.ProjectPayment;
import com.contractoros.modules.projectpayment.entity.ProjectPaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProjectPaymentRepository extends JpaRepository<ProjectPayment, Long> {

    List<ProjectPayment> findByProjectIdOrderByPaymentDateDescCreatedAtDesc(Long projectId);

    List<ProjectPayment> findByProjectIdAndPaymentTypeOrderByPaymentDateDescCreatedAtDesc(
            Long projectId,
            ProjectPaymentType paymentType
    );

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM ProjectPayment p " +
            "WHERE p.project.id = :projectId AND p.paymentType = :paymentType")
    BigDecimal sumAmountByProjectIdAndPaymentType(
            @Param("projectId") Long projectId,
            @Param("paymentType") ProjectPaymentType paymentType
    );
}
