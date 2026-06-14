package com.contractoros.modules.auth.controller;



import com.contractoros.common.dto.ApiResponse;

import com.contractoros.modules.auth.dto.AuthResponse;

import com.contractoros.modules.auth.dto.LoginRequest;

import com.contractoros.modules.auth.dto.RegisterRequest;

import com.contractoros.modules.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;



@RestController

@RequestMapping("/api/auth")

public class AuthController {



    private final AuthService authService;



    public AuthController(AuthService authService) {

        this.authService = authService;

    }



    @PostMapping("/register")

    @ResponseStatus(HttpStatus.CREATED)

    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {

        return ApiResponse.ok("Registration successful", authService.register(request));

    }



    @PostMapping("/login")

    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

        return ApiResponse.ok(authService.login(request));

    }



    @GetMapping("/me")

    public ApiResponse<AuthResponse.UserResponse> me() {

        return ApiResponse.ok(authService.getCurrentUser());

    }

}


