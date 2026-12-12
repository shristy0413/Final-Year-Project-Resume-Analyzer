package com.company.resumeanalyzer.security;

import com.company.resumeanalyzer.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMinutes;
    private final long refreshDays;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-token-minutes:30}") long accessMinutes,
                      @Value("${app.jwt.refresh-token-days:7}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public String createAccessToken(User user) {
        return createToken(user, "access", Instant.now().plus(accessMinutes, ChronoUnit.MINUTES),
                user.getRole().getName().name());
    }

    public String createRefreshToken(User user) {
        return createToken(user, "refresh", Instant.now().plus(refreshDays, ChronoUnit.DAYS), null);
    }

    private String createToken(User user, String type, Instant expiration, String role) {
        var builder = Jwts.builder().subject(user.getEmail()).id(UUID.randomUUID().toString())
                .claim("uid", user.getId()).claim("type", type)
                .issuedAt(new Date()).expiration(Date.from(expiration));
        if (role != null) builder.claim("role", role);
        return builder.signWith(key).compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public String extractUsername(String token) { return parse(token).getSubject(); }

    public boolean isValid(String token, String username) {
        try {
            Claims claims = parse(token);
            return claims.getSubject().equalsIgnoreCase(username) && claims.getExpiration().after(new Date());
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
