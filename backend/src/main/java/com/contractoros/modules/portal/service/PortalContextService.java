package com.contractoros.modules.portal.service;

import com.contractoros.common.exception.ApiException;
import com.contractoros.common.security.SecurityUtils;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.participant.entity.ParticipantType;
import com.contractoros.modules.participant.repository.ProjectParticipantRepository;
import com.contractoros.modules.portal.entity.PortalProfile;
import com.contractoros.modules.portal.entity.PortalType;
import com.contractoros.modules.portal.repository.PortalProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PortalContextService {

    private final PortalProfileRepository portalProfileRepository;
    private final ProjectParticipantRepository projectParticipantRepository;
    private final SecurityUtils securityUtils;

    public PortalContextService(
            PortalProfileRepository portalProfileRepository,
            ProjectParticipantRepository projectParticipantRepository,
            SecurityUtils securityUtils
    ) {
        this.portalProfileRepository = portalProfileRepository;
        this.projectParticipantRepository = projectParticipantRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public PortalProfile requirePortalProfile() {
        User user = securityUtils.getCurrentUser();
        return portalProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ApiException("Portal profile not found", HttpStatus.FORBIDDEN));
    }

    @Transactional(readOnly = true)
    public PortalProfile requirePortalType(PortalType portalType) {
        PortalProfile profile = requirePortalProfile();
        if (profile.getPortalType() != portalType) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return profile;
    }

    @Transactional(readOnly = true)
    public void verifyPersonParticipates(Long personId, Long projectId, ParticipantType participantType) {
        if (!projectParticipantRepository.existsByProjectIdAndPersonIdAndParticipantType(
                projectId, personId, participantType)) {
            throw new ApiException("Project not found", HttpStatus.NOT_FOUND);
        }
    }
}
