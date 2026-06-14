package com.contractoros.modules.participant.service;



import com.contractoros.common.exception.ApiException;

import com.contractoros.common.security.SecurityUtils;

import com.contractoros.modules.auth.entity.User;

import com.contractoros.modules.participant.dto.*;

import com.contractoros.modules.participant.entity.Person;

import com.contractoros.modules.participant.entity.ProjectParticipant;

import com.contractoros.modules.participant.mapper.ParticipantMapper;

import com.contractoros.modules.participant.repository.PersonRepository;

import com.contractoros.modules.participant.repository.ProjectParticipantRepository;

import com.contractoros.modules.project.entity.Project;

import com.contractoros.modules.project.repository.ProjectRepository;

import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



import java.util.List;



@Service

public class ParticipantService {



    private final PersonRepository personRepository;

    private final ProjectParticipantRepository projectParticipantRepository;

    private final ProjectRepository projectRepository;

    private final ParticipantMapper participantMapper;

    private final SecurityUtils securityUtils;



    public ParticipantService(

            PersonRepository personRepository,

            ProjectParticipantRepository projectParticipantRepository,

            ProjectRepository projectRepository,

            ParticipantMapper participantMapper,

            SecurityUtils securityUtils

    ) {

        this.personRepository = personRepository;

        this.projectParticipantRepository = projectParticipantRepository;

        this.projectRepository = projectRepository;

        this.participantMapper = participantMapper;

        this.securityUtils = securityUtils;

    }



    @Transactional(readOnly = true)

    public List<PersonResponse> getPersons() {

        User owner = securityUtils.getCurrentUser();

        return personRepository.findByOwnerIdOrderByNameAsc(owner.getId()).stream()

                .map(participantMapper::toPersonResponse)

                .toList();

    }



    @Transactional(readOnly = true)

    public PersonResponse getPerson(Long id) {

        return participantMapper.toPersonResponse(findOwnedPerson(id));

    }



    @Transactional

    public PersonResponse createPerson(CreatePersonRequest request) {

        User owner = securityUtils.getCurrentUser();



        Person person = new Person();

        person.setOwner(owner);

        person.setName(request.getName());

        person.setEmail(request.getEmail());

        person.setPhone(request.getPhone());

        person.setCompany(request.getCompany());

        person.setAddress(request.getAddress());

        person.setNotes(request.getNotes());



        return participantMapper.toPersonResponse(personRepository.save(person));

    }



    @Transactional

    public PersonResponse updatePerson(Long id, UpdatePersonRequest request) {

        Person person = findOwnedPerson(id);



        if (request.getName() != null) person.setName(request.getName());

        if (request.getEmail() != null) person.setEmail(request.getEmail());

        if (request.getPhone() != null) person.setPhone(request.getPhone());

        if (request.getCompany() != null) person.setCompany(request.getCompany());

        if (request.getAddress() != null) person.setAddress(request.getAddress());

        if (request.getNotes() != null) person.setNotes(request.getNotes());



        return participantMapper.toPersonResponse(personRepository.save(person));

    }



    @Transactional

    public void deletePerson(Long id) {

        Person person = findOwnedPerson(id);

        personRepository.delete(person);

    }



    @Transactional(readOnly = true)

    public List<ProjectParticipantResponse> getProjectParticipants(Long projectId) {

        findOwnedProject(projectId);

        return projectParticipantRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()

                .map(participantMapper::toParticipantResponse)

                .toList();

    }



    @Transactional

    public ProjectParticipantResponse assignParticipant(Long projectId, AssignParticipantRequest request) {

        Project project = findOwnedProject(projectId);

        Person person = findOwnedPerson(request.getPersonId());



        if (projectParticipantRepository.existsByProjectIdAndPersonIdAndParticipantType(

                projectId, request.getPersonId(), request.getParticipantType())) {

            throw new ApiException("Person already assigned with this role on project", HttpStatus.CONFLICT);

        }



        ProjectParticipant participant = new ProjectParticipant();

        participant.setProject(project);

        participant.setPerson(person);

        participant.setParticipantType(request.getParticipantType());

        participant.setNotes(request.getNotes());



        return participantMapper.toParticipantResponse(projectParticipantRepository.save(participant));

    }



    @Transactional

    public void removeParticipant(Long projectId, Long participantId) {

        findOwnedProject(projectId);



        ProjectParticipant participant = projectParticipantRepository.findByIdAndProjectId(participantId, projectId)

                .orElseThrow(() -> new ApiException("Participant assignment not found", HttpStatus.NOT_FOUND));



        projectParticipantRepository.delete(participant);

    }



    private Person findOwnedPerson(Long id) {

        User owner = securityUtils.getCurrentUser();

        return personRepository.findByIdAndOwnerId(id, owner.getId())

                .orElseThrow(() -> new ApiException("Person not found", HttpStatus.NOT_FOUND));

    }



    private Project findOwnedProject(Long id) {

        User owner = securityUtils.getCurrentUser();

        return projectRepository.findByIdAndOwnerId(id, owner.getId())

                .orElseThrow(() -> new ApiException("Project not found", HttpStatus.NOT_FOUND));

    }

}


