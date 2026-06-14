package com.contractoros.modules.participant.dto;



import com.contractoros.modules.participant.entity.ParticipantType;



import java.time.Instant;



public record ProjectParticipantResponse(

        Long id,

        Long projectId,

        PersonResponse person,

        ParticipantType participantType,

        String notes,

        Instant createdAt

) {}


