package com.contractoros.modules.participant.mapper;



import com.contractoros.modules.participant.dto.PersonResponse;

import com.contractoros.modules.participant.dto.ProjectParticipantResponse;

import com.contractoros.modules.participant.entity.Person;

import com.contractoros.modules.participant.entity.ProjectParticipant;

import org.springframework.stereotype.Component;



@Component

public class ParticipantMapper {



    public PersonResponse toPersonResponse(Person person) {

        return new PersonResponse(

                person.getId(),

                person.getName(),

                person.getEmail(),

                person.getPhone(),

                person.getCompany(),

                person.getAddress(),

                person.getNotes(),

                person.getCreatedAt(),

                person.getUpdatedAt()

        );

    }



    public ProjectParticipantResponse toParticipantResponse(ProjectParticipant participant) {

        return new ProjectParticipantResponse(

                participant.getId(),

                participant.getProject().getId(),

                toPersonResponse(participant.getPerson()),

                participant.getParticipantType(),

                participant.getNotes(),

                participant.getCreatedAt()

        );

    }

}


