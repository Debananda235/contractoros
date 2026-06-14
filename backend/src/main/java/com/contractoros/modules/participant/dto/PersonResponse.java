package com.contractoros.modules.participant.dto;



import java.time.Instant;



public record PersonResponse(

        Long id,

        String name,

        String email,

        String phone,

        String company,

        String address,

        String notes,

        Instant createdAt,

        Instant updatedAt

) {}


