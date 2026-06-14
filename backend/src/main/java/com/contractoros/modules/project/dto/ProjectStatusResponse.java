package com.contractoros.modules.project.dto;



public record ProjectStatusResponse(

        Long id,

        String name,

        String color,

        Integer sortOrder,

        Boolean isSystem

) {}


