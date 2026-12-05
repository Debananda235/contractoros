package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.LabourHisab;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LabourHisabRepository extends JpaRepository<LabourHisab, Long> {
    Optional<LabourHisab> findFirstByLabourerIdOrderByThroughDateDesc(Long labourerId);

    List<LabourHisab> findByLabourerIdOrderByThroughDateDesc(Long labourerId);
}
