package com.contractoros.modules.auth.service;



import com.contractoros.common.exception.ApiException;

import com.contractoros.common.security.CustomUserDetailsService;

import com.contractoros.common.security.JwtService;

import com.contractoros.common.security.SecurityUtils;

import com.contractoros.modules.auth.dto.AuthResponse;

import com.contractoros.modules.auth.dto.LoginRequest;

import com.contractoros.modules.auth.dto.RegisterRequest;

import com.contractoros.modules.auth.entity.User;

import com.contractoros.modules.auth.mapper.AuthMapper;

import com.contractoros.modules.auth.repository.UserRepository;

import com.contractoros.modules.role.entity.Role;

import com.contractoros.modules.role.repository.RoleRepository;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



import java.util.Set;



@Service

public class AuthService {



    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final CustomUserDetailsService userDetailsService;

    private final SecurityUtils securityUtils;

    private final AuthMapper authMapper;



    public AuthService(

            UserRepository userRepository,

            RoleRepository roleRepository,

            PasswordEncoder passwordEncoder,

            AuthenticationManager authenticationManager,

            JwtService jwtService,

            CustomUserDetailsService userDetailsService,

            SecurityUtils securityUtils,

            AuthMapper authMapper

    ) {

        this.userRepository = userRepository;

        this.roleRepository = roleRepository;

        this.passwordEncoder = passwordEncoder;

        this.authenticationManager = authenticationManager;

        this.jwtService = jwtService;

        this.userDetailsService = userDetailsService;

        this.securityUtils = securityUtils;

        this.authMapper = authMapper;

    }



    @Transactional

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new ApiException("Email already registered", HttpStatus.CONFLICT);

        }



        Role contractorRole = roleRepository.findByName("CONTRACTOR")

                .orElseThrow(() -> new ApiException("Default role not found", HttpStatus.INTERNAL_SERVER_ERROR));



        User user = new User();

        user.setEmail(request.getEmail());

        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        user.setFirstName(request.getFirstName());

        user.setLastName(request.getLastName());

        user.setPhone(request.getPhone());

        user.setCompanyName(request.getCompanyName());

        user.setRoles(Set.of(contractorRole));



        user = userRepository.save(user);

        return buildAuthResponse(user);

    }



    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(

                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())

        );



        User user = userDetailsService.loadEntityByEmail(request.getEmail());

        return buildAuthResponse(user);

    }



    public AuthResponse.UserResponse getCurrentUser() {

        User user = securityUtils.getCurrentUser();

        return authMapper.toUserResponse(user);

    }



    private AuthResponse buildAuthResponse(User user) {

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());

        String token = jwtService.generateToken(userDetails, user.getId());



        return new AuthResponse(token, "Bearer", authMapper.toUserResponse(user));

    }

}


