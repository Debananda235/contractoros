package com.contractoros.modules.participant.entity;



import com.contractoros.common.entity.AuditableEntity;

import com.contractoros.modules.auth.entity.User;

import jakarta.persistence.*;



@Entity

@Table(name = "persons")

public class Person extends AuditableEntity {



    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;



    @ManyToOne(fetch = FetchType.LAZY, optional = false)

    @JoinColumn(name = "owner_id", nullable = false)

    private User owner;



    @Column(nullable = false)

    private String name;



    private String email;



    private String phone;



    private String company;



    private String address;



    private String notes;



    public Person() {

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



    public String getEmail() {

        return email;

    }



    public void setEmail(String email) {

        this.email = email;

    }



    public String getPhone() {

        return phone;

    }



    public void setPhone(String phone) {

        this.phone = phone;

    }



    public String getCompany() {

        return company;

    }



    public void setCompany(String company) {

        this.company = company;

    }



    public String getAddress() {

        return address;

    }



    public void setAddress(String address) {

        this.address = address;

    }



    public String getNotes() {

        return notes;

    }



    public void setNotes(String notes) {

        this.notes = notes;

    }

}


