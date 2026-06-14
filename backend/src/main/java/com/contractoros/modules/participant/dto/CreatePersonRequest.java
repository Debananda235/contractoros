package com.contractoros.modules.participant.dto;



import jakarta.validation.constraints.NotBlank;



public class CreatePersonRequest {



    @NotBlank

    private String name;



    private String email;

    private String phone;

    private String company;

    private String address;

    private String notes;



    public CreatePersonRequest() {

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


