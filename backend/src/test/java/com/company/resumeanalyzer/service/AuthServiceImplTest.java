package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.LoginRequest;
import com.company.resumeanalyzer.dto.RegisterRequest;
import com.company.resumeanalyzer.entity.Role;
import com.company.resumeanalyzer.entity.RoleName;
import com.company.resumeanalyzer.entity.User;
import com.company.resumeanalyzer.repository.RefreshTokenRepository;
import com.company.resumeanalyzer.repository.RoleRepository;
import com.company.resumeanalyzer.repository.UserRepository;
import com.company.resumeanalyzer.security.JwtService;
import com.company.resumeanalyzer.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {
    private UserRepository users;
    private RoleRepository roles;
    private RefreshTokenRepository refreshTokens;
    private PasswordEncoder encoder;
    private AuthenticationManager authenticationManager;
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        roles = mock(RoleRepository.class);
        refreshTokens = mock(RefreshTokenRepository.class);
        encoder = mock(PasswordEncoder.class);
        authenticationManager = mock(AuthenticationManager.class);
        service = new AuthServiceImpl(users, roles, refreshTokens, encoder, authenticationManager,
                new JwtService("resume-analyzer-test-secret-key-that-is-at-least-256-bits-long", 30, 7));
        when(encoder.encode(anyString())).thenReturn("encoded-password");
    }

    @Test
    void registerNormalizesEmailAndIssuesTokenPair() {
        when(users.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(roles.findByName(RoleName.RECRUITER)).thenReturn(Optional.of(new Role(RoleName.RECRUITER)));
        when(users.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(17L);
            return user;
        });
        when(refreshTokens.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.register(new RegisterRequest("Ada", "Lovelace", " ADA@EXAMPLE.COM ",
                "password-123", RoleName.RECRUITER));

        assertEquals("ada@example.com", response.email());
        assertEquals("RECRUITER", response.role());
        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        verify(users).save(argThat(user -> user.getEmail().equals("ada@example.com")));
    }

    @Test
    void loginAuthenticatesAndIssuesTokenPair() {
        User user = new User();
        user.setId(21L);
        user.setEmail("candidate@example.com");
        user.setRole(new Role(RoleName.CANDIDATE));
        when(users.findByEmailIgnoreCase("candidate@example.com")).thenReturn(Optional.of(user));
        when(refreshTokens.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.login(new LoginRequest("CANDIDATE@example.com", "password-123"));

        assertEquals(21L, response.userId());
        assertEquals("candidate@example.com", response.email());
        assertNotNull(response.accessToken());
        verify(authenticationManager).authenticate(any());
    }
}
