package com.contractoros.modules.bill.repository;

import com.contractoros.modules.bill.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findByProjectIdOrderByBillDateDescCreatedAtDesc(Long projectId);

    Optional<Bill> findByIdAndProjectId(Long id, Long projectId);

    @Query("SELECT COALESCE(SUM(b.amount), 0) FROM Bill b WHERE b.project.id = :projectId")
    BigDecimal sumAmountByProjectId(@Param("projectId") Long projectId);
}
