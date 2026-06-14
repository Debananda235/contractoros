package com.contractoros.modules.auth.dto;



import java.util.Set;



public record AuthResponse(String token, String tokenType, UserResponse user) {



    public record UserResponse(

            Long id,

            String email,

            String firstName,

            String lastName,

            String phone,

            String companyName,

            Set<String> roles,

            String portalType

    ) {}

}


