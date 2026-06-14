package com.contractoros.modules.project.repository;

import com.contractoros.modules.project.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectStatusRepository extends JpaRepository<ProjectStatus, Long> {

    @Query("SELECT s FROM ProjectStatus s WHERE s.isSystem = true OR s.owner.id = :ownerId ORDER BY s.sortOrder")
    List<ProjectStatus> findAvailableForOwner(@Param("ownerId") Long ownerId);

    @Query("SELECT s FROM ProjectStatus s WHERE (s.isSystem = true OR s.owner.id = :ownerId) AND s.id = :id")
    Optional<ProjectStatus> findByIdForOwner(@Param("id") Long id, @Param("ownerId") Long ownerId);

    @Query("SELECT s FROM ProjectStatus s WHERE s.isSystem = true AND s.name = :name")
    Optional<ProjectStatus> findSystemStatusByName(@Param("name") String name);

    @Query("SELECT s FROM ProjectStatus s WHERE s.owner.id = :ownerId AND s.name = :name")
    Optional<ProjectStatus> findByOwnerIdAndName(@Param("ownerId") Long ownerId, @Param("name") String name);
}
