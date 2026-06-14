package com.contractoros.modules.timeline.repository;

import com.contractoros.modules.timeline.entity.ActivityTimeline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityTimelineRepository extends JpaRepository<ActivityTimeline, Long> {

    List<ActivityTimeline> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    List<ActivityTimeline> findTop50ByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<ActivityTimeline> findTop5ByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
