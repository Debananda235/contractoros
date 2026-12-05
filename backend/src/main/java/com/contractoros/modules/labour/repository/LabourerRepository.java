package com.contractoros.modules.labour.repository;

import com.contractoros.modules.labour.entity.Labourer;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface LabourerRepository extends JpaRepository<Labourer, Long> {

    List<Labourer> findByOwnerIdOrderByNameAsc(Long ownerId);

    List<Labourer> findByOwnerIdAndActiveTrueOrderByNameAsc(Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Labourer> findLockedByIdAndOwnerId(Long id, Long ownerId);

    Optional<Labourer> findByIdAndOwnerId(Long id, Long ownerId);
}
