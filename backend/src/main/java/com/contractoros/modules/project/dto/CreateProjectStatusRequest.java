package com.contractoros.modules.project.dto;



import jakarta.validation.constraints.NotBlank;



public class CreateProjectStatusRequest {



    @NotBlank

    private String name;



    private String color;



    private Integer sortOrder;



    public CreateProjectStatusRequest() {

    }



    public String getName() {

        return name;

    }



    public void setName(String name) {

        this.name = name;

    }



    public String getColor() {

        return color;

    }



    public void setColor(String color) {

        this.color = color;

    }



    public Integer getSortOrder() {

        return sortOrder;

    }



    public void setSortOrder(Integer sortOrder) {

        this.sortOrder = sortOrder;

    }

}


