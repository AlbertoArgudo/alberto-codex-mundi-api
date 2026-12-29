package com.alberto.codexmundi.service;

import com.alberto.codexmundi.domain.User;
import com.alberto.codexmundi.dto.AuthResponse;
import com.alberto.codexmundi.dto.LoginRequest;
import com.alberto.codexmundi.dto.RegisterRequest;
import com.alberto.codexmundi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtEncoder jwtEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                jwtEncoder,
                "codex-mundi-api",
                3600
        );
    }

    @Test
    void shouldRejectDuplicateEmailOnRegister() {
        RegisterRequest request = new RegisterRequest(
                "  ALBERTO@example.com ",
                "StrongPass123!",
                "Alberto"
        );

        when(userRepository.existsByEmailIgnoreCase("alberto@example.com"))
                .thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldRegisterUserAndReturnToken() {
        UUID userId = UUID.randomUUID();
        User savedUser = mock(User.class);
        when(savedUser.getId()).thenReturn(userId);
        when(savedUser.getEmail()).thenReturn("alberto@example.com");
        when(savedUser.getDisplayName()).thenReturn("Alberto");

        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("signed-token");

        when(userRepository.existsByEmailIgnoreCase("alberto@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("StrongPass123!")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        AuthResponse response = authService.register(
                new RegisterRequest("ALBERTO@example.com", "StrongPass123!", "Alberto")
        );

        assertEquals("signed-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(userId, response.userId());
        assertEquals("alberto@example.com", response.email());
    }

    @Test
    void shouldRejectInvalidPasswordOnLogin() {
        User user = mock(User.class);
        when(user.getPasswordHash()).thenReturn("hashed-password");

        when(userRepository.findByEmailIgnoreCase("alberto@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass!", "hashed-password"))
                .thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(new LoginRequest("alberto@example.com", "WrongPass!"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }
}
