package com.contractoros.modules.role.service;



import com.contractoros.modules.role.dto.RoleResponse;

import com.contractoros.modules.role.repository.RoleRepository;

import org.springframework.stereotype.Service;



import java.util.List;



@Service

public class RoleService {



    private final RoleRepository roleRepository;



    public RoleService(RoleRepository roleRepository) {

        this.roleRepository = roleRepository;

    }



    public List<RoleResponse> getAllRoles() {

        return roleRepository.findAll().stream()

                .map(role -> new RoleResponse(role.getId(), role.getName(), role.getDescription()))

                .toList();

    }

}


