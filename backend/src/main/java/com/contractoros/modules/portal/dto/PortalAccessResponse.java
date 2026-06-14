package com.contractoros.modules.portal.dto;

import com.contractoros.modules.portal.entity.PortalType;

public record PortalAccessResponse(
        boolean enabled,
        String email,
        PortalType portalType
) {
}
