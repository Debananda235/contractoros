package com.contractoros.modules.auth.mapper;

import com.contractoros.modules.auth.dto.AuthResponse;
import com.contractoros.modules.auth.entity.User;
import com.contractoros.modules.portal.repository.PortalProfileRepository;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class AuthMapper {

    private final PortalProfileRepository portalProfileRepository;

    public AuthMapper(PortalProfileRepository portalProfileRepository) {
        this.portalProfileRepository = portalProfileRepository;
    }

    public AuthResponse.UserResponse toUserResponse(User user) {
        String portalType = portalProfileRepository.findByUserId(user.getId())
                .map(profile -> profile.getPortalType().name())
                .orElse(null);

        return new AuthResponse.UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getCompanyName(),
                user.getRoles().stream()
                        .map(role -> role.getName())
                        .collect(Collectors.toSet()),
                portalType
        );
    }
}
