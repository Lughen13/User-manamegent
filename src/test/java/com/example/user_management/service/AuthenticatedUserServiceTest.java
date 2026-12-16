package com.example.user_management.service;

import com.example.user_management.entities.User;
import com.example.user_management.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticatedUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthenticatedUserService authenticatedUserService;

    @Test
    void getAuthenticatedUser_shouldReturnUser_whenSubjectExists() {

        // ARRANGE
        String subject = "keycloak-user-123";

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        User user = new User();
        user.setId(10L);
        user.setUsername("luca");
        user.setKeycloakSubject(subject);

        when(userRepository.findByKeycloakSubject(subject))
                .thenReturn(Optional.of(user));

        // ACT
        User result =
                authenticatedUserService.getAuthenticatedUser(jwt);

        // ASSERT
        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("luca", result.getUsername());
        assertEquals(subject, result.getKeycloakSubject());

        verify(userRepository)
                .findByKeycloakSubject(subject);
    }

    @Test
    void getAuthenticatedUser_shouldThrowException_whenUserNotLinked() {

        // ARRANGE
        String subject = "keycloak-unknown-user";

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(userRepository.findByKeycloakSubject(subject))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> authenticatedUserService.getAuthenticatedUser(jwt)
        );

        assertEquals(
                "Utente Keycloak non associato a Teddit",
                exception.getMessage()
        );

        verify(userRepository).findByKeycloakSubject(subject);
    }

    @Test
    void getAuthenticatedUser_shouldThrowException_whenSubjectIsBlank() {

        // ARRANGE
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject(" ")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> authenticatedUserService.getAuthenticatedUser(jwt)
        );

        assertEquals(
                "Identità autenticata non valida",
                exception.getMessage()
        );

        // Non deve interrogare il database
        verifyNoInteractions(userRepository);
    }

    @Test
    void getAuthenticatedUserId_shouldReturnInternalUserId() {

        // ARRANGE
        String subject = "keycloak-user-123";

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        User user = new User();
        user.setId(10L);
        user.setUsername("luca");
        user.setKeycloakSubject(subject);

        when(userRepository.findByKeycloakSubject(subject))
                .thenReturn(Optional.of(user));

        // ACT
        Long result =
                authenticatedUserService.getAuthenticatedUserId(jwt);

        // ASSERT
        assertEquals(10L, result);

        verify(userRepository)
                .findByKeycloakSubject(subject);
    }

}