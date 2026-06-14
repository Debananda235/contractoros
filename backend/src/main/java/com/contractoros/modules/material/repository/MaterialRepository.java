package com.contractoros.modules.material.repository;

import com.contractoros.modules.material.entity.Material;
import com.contractoros.modules.material.entity.MaterialResponsibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    @Query("""
            SELECT COALESCE(SUM(m.totalCost), 0) FROM Material m
            WHERE m.project.id = :projectId AND m.responsibility = :responsibility
            """)
    BigDecimal sumTotalCostByProjectIdAndResponsibility(
            @Param("projectId") Long projectId,
            @Param("responsibility") MaterialResponsibility responsibility
    );

    default BigDecimal sumContractorCostByProjectId(Long projectId) {
        return sumTotalCostByProjectIdAndResponsibility(projectId, MaterialResponsibility.CONTRACTOR);
    }
}
