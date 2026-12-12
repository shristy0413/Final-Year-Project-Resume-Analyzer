package com.company.resumeanalyzer.security;

import com.company.resumeanalyzer.entity.Role;
import com.company.resumeanalyzer.entity.RoleName;
import com.company.resumeanalyzer.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtService jwtService = new JwtService(
            "resume-analyzer-test-secret-key-that-is-at-least-256-bits-long",
            30, 7);

    @Test
    void createsAndValidatesAccessAndRefreshTokens() {
        User user = new User();
        user.setId(42L);
        user.setEmail("candidate@example.com");
        user.setRole(new Role(RoleName.CANDIDATE));

        String access = jwtService.createAccessToken(user);
        String refresh = jwtService.createRefreshToken(user);

        assertTrue(jwtService.isValid(access, user.getEmail()));
        assertEquals("42", jwtService.parse(access).get("uid").toString());
        assertEquals("CANDIDATE", jwtService.parse(access).get("role"));
        assertEquals("refresh", jwtService.parse(refresh).get("type"));
        assertNotNull(jwtService.parse(access).getId());
        assertFalse(jwtService.isValid(access, "other@example.com"));
    }
}
