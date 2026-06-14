package com.contractoros.modules.participant.dto;



import com.contractoros.modules.participant.entity.ParticipantType;

import jakarta.validation.constraints.NotNull;



public class AssignParticipantRequest {



    @NotNull

    private Long personId;



    @NotNull

    private ParticipantType participantType;



    private String notes;



    public AssignParticipantRequest() {

    }



    public Long getPersonId() {

        return personId;

    }



    public void setPersonId(Long personId) {

        this.personId = personId;

    }



    public ParticipantType getParticipantType() {

        return participantType;

    }



    public void setParticipantType(ParticipantType participantType) {

        this.participantType = participantType;

    }



    public String getNotes() {

        return notes;

    }



    public void setNotes(String notes) {

        this.notes = notes;

    }

}


