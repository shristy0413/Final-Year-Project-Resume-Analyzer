package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.dto.AuthResponse;
import com.company.resumeanalyzer.dto.LoginRequest;
import com.company.resumeanalyzer.dto.RegisterRequest;
import com.company.resumeanalyzer.entity.*;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.company.resumeanalyzer.exception.ResourceNotFoundException;
import com.company.resumeanalyzer.exception.UnauthorizedException;
import com.company.resumeanalyzer.repository.RefreshTokenRepository;
import com.company.resumeanalyzer.repository.RoleRepository;
import com.company.resumeanalyzer.repository.UserRepository;
import com.company.resumeanalyzer.security.JwtService;
import com.company.resumeanalyzer.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    @Value("${app.jwt.refresh-token-days:7}") private long refreshDays;

    @Transactional
    @Override public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmailIgnoreCase(email)) throw new BadRequestException("Email already registered");
        Role role = roles.findByName(request.role())
                .orElseThrow(() -> new BadRequestException("Role not found"));
        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        if (request.role() == RoleName.CANDIDATE) user.setCandidateNumber(nextCandidateNumber());
        return issue(users.save(user));
    }

    @Transactional
    @Override public AuthResponse login(LoginRequest request) {
        String email = normalize(request.email());
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Invalid credentials");
        }
        return issue(users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials")));
    }

    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResponse refresh(String token) {
        RefreshToken oldToken = refreshTokens.findByTokenAndRevokedFalse(token)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (oldToken.getExpiresAt().isBefore(Instant.now())) {
            oldToken.setRevoked(true);
            refreshTokens.save(oldToken);
            throw new UnauthorizedException("Refresh token expired");
        }
        User user = oldToken.getUser();
        try {
            if (!jwtService.parse(token).getSubject().equalsIgnoreCase(user.getEmail()))
                throw new UnauthorizedException("Invalid refresh token");
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        oldToken.setRevoked(true);
        refreshTokens.save(oldToken);
        return issue(user);
    }

    private String nextCandidateNumber() {
        for (int attempt = 0; attempt < 50; attempt++) {
            String number = Integer.toString(ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
            if (!users.existsByCandidateNumber(number)) return number;
        }
        throw new BadRequestException("Unable to assign candidate number");
    }

    private AuthResponse issue(User user) {
        String access = jwtService.createAccessToken(user);
        String refresh = jwtService.createRefreshToken(user);
        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setToken(refresh);
        entity.setExpiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS));
        entity.setRevoked(false);
        refreshTokens.save(entity);
        return new AuthResponse(user.getId(), user.getCandidateNumber(), user.getEmail(),
                user.getRole().getName().name(), access, refresh);
    }

    private String normalize(String email) { return email.trim().toLowerCase(java.util.Locale.ROOT); }
}
