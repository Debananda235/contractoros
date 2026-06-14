package com.contractoros.modules.participant.entity;



import com.contractoros.modules.project.entity.Project;

import jakarta.persistence.*;



import java.time.Instant;



@Entity

@Table(

        name = "project_participants",

        uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "person_id", "participant_type"})

)

public class ProjectParticipant {



    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;



    @ManyToOne(fetch = FetchType.LAZY, optional = false)

    @JoinColumn(name = "project_id", nullable = false)

    private Project project;



    @ManyToOne(fetch = FetchType.EAGER, optional = false)

    @JoinColumn(name = "person_id", nullable = false)

    private Person person;



    @Enumerated(EnumType.STRING)

    @Column(name = "participant_type", nullable = false, length = 50)

    private ParticipantType participantType;



    private String notes;



    @Column(name = "created_at", nullable = false, updatable = false)

    private Instant createdAt = Instant.now();



    public ProjectParticipant() {

    }



    public Long getId() {

        return id;

    }



    public void setId(Long id) {

        this.id = id;

    }



    public Project getProject() {

        return project;

    }



    public void setProject(Project project) {

        this.project = project;

    }



    public Person getPerson() {

        return person;

    }



    public void setPerson(Person person) {

        this.person = person;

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



    public Instant getCreatedAt() {

        return createdAt;

    }



    public void setCreatedAt(Instant createdAt) {

        this.createdAt = createdAt;

    }

}


