package com.contractoros.modules.progress.repository;

import com.contractoros.modules.progress.entity.WorkProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkProgressRepository extends JpaRepository<WorkProgress, Long> {

    List<WorkProgress> findByProjectIdOrderByReportedDateDescCreatedAtDesc(Long projectId);

    Optional<WorkProgress> findFirstByProjectIdOrderByReportedDateDescCreatedAtDesc(Long projectId);
}
