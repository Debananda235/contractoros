package com.contractoros.modules.participant.controller;



import com.contractoros.common.dto.ApiResponse;

import com.contractoros.modules.participant.dto.*;

import com.contractoros.modules.participant.service.ParticipantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;



import java.util.List;



@RestController

public class ParticipantController {



    private final ParticipantService participantService;



    public ParticipantController(ParticipantService participantService) {

        this.participantService = participantService;

    }



    @GetMapping("/api/persons")

    public ApiResponse<List<PersonResponse>> getPersons() {

        return ApiResponse.ok(participantService.getPersons());

    }



    @GetMapping("/api/persons/{id}")

    public ApiResponse<PersonResponse> getPerson(@PathVariable Long id) {

        return ApiResponse.ok(participantService.getPerson(id));

    }



    @PostMapping("/api/persons")

    @ResponseStatus(HttpStatus.CREATED)

    public ApiResponse<PersonResponse> createPerson(@Valid @RequestBody CreatePersonRequest request) {

        return ApiResponse.ok("Person created", participantService.createPerson(request));

    }



    @PutMapping("/api/persons/{id}")

    public ApiResponse<PersonResponse> updatePerson(

            @PathVariable Long id,

            @Valid @RequestBody UpdatePersonRequest request

    ) {

        return ApiResponse.ok("Person updated", participantService.updatePerson(id, request));

    }



    @DeleteMapping("/api/persons/{id}")

    @ResponseStatus(HttpStatus.NO_CONTENT)

    public void deletePerson(@PathVariable Long id) {

        participantService.deletePerson(id);

    }



    @GetMapping("/api/projects/{projectId}/participants")

    public ApiResponse<List<ProjectParticipantResponse>> getProjectParticipants(@PathVariable Long projectId) {

        return ApiResponse.ok(participantService.getProjectParticipants(projectId));

    }



    @PostMapping("/api/projects/{projectId}/participants")

    @ResponseStatus(HttpStatus.CREATED)

    public ApiResponse<ProjectParticipantResponse> assignParticipant(

            @PathVariable Long projectId,

            @Valid @RequestBody AssignParticipantRequest request

    ) {

        return ApiResponse.ok("Participant assigned", participantService.assignParticipant(projectId, request));

    }



    @DeleteMapping("/api/projects/{projectId}/participants/{participantId}")

    @ResponseStatus(HttpStatus.NO_CONTENT)

    public void removeParticipant(@PathVariable Long projectId, @PathVariable Long participantId) {

        participantService.removeParticipant(projectId, participantId);

    }

}


