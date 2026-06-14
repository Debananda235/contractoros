package com.contractoros.modules.project.dto;



import java.time.Instant;

import java.time.LocalDate;



public record ProjectResponse(

        Long id,

        String name,

        String siteAddress,

        LocalDate startDate,

        LocalDate endDate,

        ProjectStatusResponse status,

        String notes,

        Instant createdAt,

        Instant updatedAt

) {}


