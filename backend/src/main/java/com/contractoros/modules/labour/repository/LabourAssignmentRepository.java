package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LabourAssignmentRepository extends JpaRepository<LabourAssignment, Long> {

    List<LabourAssignment> findByLabourerIdAndActiveTrueOrderByAssignedAtDesc(Long labourerId);

    Optional<LabourAssignment> findByIdAndLabourerId(Long id, Long labourerId);

    boolean existsByLabourerIdAndProjectId(Long labourerId, Long projectId);

    long countByLabourerIdAndActiveTrue(Long labourerId);
}
