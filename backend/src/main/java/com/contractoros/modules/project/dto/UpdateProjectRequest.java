package com.contractoros.modules.project.dto;



import java.time.LocalDate;



public class UpdateProjectRequest {



    private String name;

    private String siteAddress;

    private LocalDate startDate;

    private LocalDate endDate;

    private Long statusId;

    private String notes;



    public UpdateProjectRequest() {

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



    public Long getStatusId() {

        return statusId;

    }



    public void setStatusId(Long statusId) {

        this.statusId = statusId;

    }



    public String getNotes() {

        return notes;

    }



    public void setNotes(String notes) {

        this.notes = notes;

    }

}


