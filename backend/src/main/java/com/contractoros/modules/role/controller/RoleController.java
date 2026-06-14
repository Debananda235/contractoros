package com.contractoros.modules.role.controller;



import com.contractoros.common.dto.ApiResponse;

import com.contractoros.modules.role.dto.RoleResponse;

import com.contractoros.modules.role.service.RoleService;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import java.util.List;



@RestController

@RequestMapping("/api/roles")

public class RoleController {



    private final RoleService roleService;



    public RoleController(RoleService roleService) {

        this.roleService = roleService;

    }



    @GetMapping

    public ApiResponse<List<RoleResponse>> getRoles() {

        return ApiResponse.ok(roleService.getAllRoles());

    }

}


