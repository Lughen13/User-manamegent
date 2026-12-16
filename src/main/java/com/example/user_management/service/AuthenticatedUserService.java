package com.example.user_management.service;

import com.example.user_management.entities.User;
import com.example.user_management.repository.UserRepository;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public AuthenticatedUserService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User getAuthenticatedUser(Jwt jwt) {

        if (jwt == null || jwt.getSubject() == null ||
                jwt.getSubject().isBlank()) {

            throw new IllegalArgumentException(
                    "Identità autenticata non valida"
            );
        }

        return userRepository
                .findByKeycloakSubject(jwt.getSubject())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Utente Keycloak non associato a Teddit"
                        )
                );
    }

    @Transactional(readOnly = true)
    public Long getAuthenticatedUserId(Jwt jwt) {

        return getAuthenticatedUser(jwt).getId();
    }
}