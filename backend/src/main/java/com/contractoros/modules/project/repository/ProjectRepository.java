package com.contractoros.modules.project.repository;

import com.contractoros.modules.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    @Query("SELECT p FROM Project p WHERE p.owner.id = :ownerId AND p.status.id = :statusId ORDER BY p.createdAt DESC")
    List<Project> findByOwnerIdAndStatusId(@Param("ownerId") Long ownerId, @Param("statusId") Long statusId);

    @Query("""
            SELECT COUNT(a) > 0 FROM LabourAttendance a
            WHERE a.project.id = :projectId
              AND EXISTS (SELECT h.id FROM LabourHisab h
                          WHERE h.labourer.id = a.labourer.id AND h.throughDate >= a.attendanceDate)
            """)
    boolean hasConfirmedAttendance(@Param("projectId") Long projectId);

    Optional<Project> findByIdAndOwnerId(Long id, Long ownerId);
}
