package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenAndRevokedFalse(String token);
    long deleteByRevokedTrueOrExpiresAtBefore(Instant expiresAt);
}
