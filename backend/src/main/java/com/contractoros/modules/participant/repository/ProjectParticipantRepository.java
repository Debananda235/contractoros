package com.contractoros.modules.participant.repository;

import com.contractoros.modules.participant.entity.ParticipantType;
import com.contractoros.modules.participant.entity.ProjectParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectParticipantRepository extends JpaRepository<ProjectParticipant, Long> {

    List<ProjectParticipant> findByProjectIdOrderByCreatedAtAsc(Long projectId);

    List<ProjectParticipant> findByProjectIdAndParticipantType(Long projectId, ParticipantType type);

    Optional<ProjectParticipant> findByIdAndProjectId(Long id, Long projectId);

    boolean existsByProjectIdAndPersonIdAndParticipantType(Long projectId, Long personId, ParticipantType type);

    List<ProjectParticipant> findByPersonIdAndParticipantTypeOrderByCreatedAtDesc(
            Long personId,
            ParticipantType participantType
    );
}
