package com.contractoros.modules.portal.dto;

import com.contractoros.modules.project.dto.ProjectStatusResponse;

public record PortalProjectListItemResponse(
        Long id,
        String name,
        String siteAddress,
        ProjectStatusResponse status,
        Integer latestProgressPercent
) {
}
