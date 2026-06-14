package com.contractoros.modules.portal.repository;

import com.contractoros.modules.portal.entity.PortalProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PortalProfileRepository extends JpaRepository<PortalProfile, Long> {

    Optional<PortalProfile> findByUserId(Long userId);

    Optional<PortalProfile> findByLabourerId(Long labourerId);

    Optional<PortalProfile> findByPersonId(Long personId);

    boolean existsByLabourerId(Long labourerId);

    boolean existsByPersonId(Long personId);
}
