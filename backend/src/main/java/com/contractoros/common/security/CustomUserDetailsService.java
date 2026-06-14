package com.contractoros.common.security;



import com.contractoros.modules.auth.entity.User;

import com.contractoros.modules.auth.repository.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;



import java.util.stream.Collectors;



@Service

public class CustomUserDetailsService implements UserDetailsService {



    private final UserRepository userRepository;



    public CustomUserDetailsService(UserRepository userRepository) {

        this.userRepository = userRepository;

    }



    @Override

    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)

                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));



        return new org.springframework.security.core.userdetails.User(

                user.getEmail(),

                user.getPasswordHash(),

                user.getEnabled(),

                true,

                true,

                true,

                user.getRoles().stream()

                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))

                        .collect(Collectors.toSet())

        );

    }



    public User loadEntityByEmail(String email) {

        return userRepository.findByEmail(email)

                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

    }



    public User loadEntityById(Long id) {

        return userRepository.findById(id)

                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));

    }

}


