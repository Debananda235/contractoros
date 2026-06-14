package com.contractoros.modules.project.entity;



import com.contractoros.common.entity.AuditableEntity;

import com.contractoros.modules.auth.entity.User;

import jakarta.persistence.*;



import java.time.LocalDate;



@Entity

@Table(name = "projects")

public class Project extends AuditableEntity {



    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;



    @ManyToOne(fetch = FetchType.LAZY, optional = false)

    @JoinColumn(name = "owner_id", nullable = false)

    private User owner;



    @Column(nullable = false)

    private String name;



    @Column(name = "site_address")

    private String siteAddress;



    @Column(name = "start_date")

    private LocalDate startDate;



    @Column(name = "end_date")

    private LocalDate endDate;



    @ManyToOne(fetch = FetchType.EAGER, optional = false)

    @JoinColumn(name = "status_id", nullable = false)

    private ProjectStatus status;



    private String notes;



    public Project() {

    }



    public Long getId() {

        return id;

    }



    public void setId(Long id) {

        this.id = id;

    }



    public User getOwner() {

        return owner;

    }



    public void setOwner(User owner) {

        this.owner = owner;

    }



    public String getName() {

        return name;

    }



    public void setName(String name) {

        this.name = name;

    }



    public String getSiteAddress() {

        return siteAddress;

    }



    public void setSiteAddress(String siteAddress) {

        this.siteAddress = siteAddress;

    }



    public LocalDate getStartDate() {

        return startDate;

    }



    public void setStartDate(LocalDate startDate) {

        this.startDate = startDate;

    }



    public LocalDate getEndDate() {

        return endDate;

    }



    public void setEndDate(LocalDate endDate) {

        this.endDate = endDate;

    }



    public ProjectStatus getStatus() {

        return status;

    }



    public void setStatus(ProjectStatus status) {

        this.status = status;

    }



    public String getNotes() {

        return notes;

    }



    public void setNotes(String notes) {

        this.notes = notes;

    }

}


