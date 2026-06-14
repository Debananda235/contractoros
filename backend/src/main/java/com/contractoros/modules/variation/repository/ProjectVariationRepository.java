package com.contractoros.modules.variation.repository;

import com.contractoros.modules.variation.entity.ProjectVariation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectVariationRepository extends JpaRepository<ProjectVariation, Long> {

    List<ProjectVariation> findByProjectIdOrderByEffectiveDateDescCreatedAtDesc(Long projectId);
}
