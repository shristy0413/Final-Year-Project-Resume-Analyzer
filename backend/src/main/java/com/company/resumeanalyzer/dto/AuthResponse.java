package com.company.resumeanalyzer.dto;

public record AuthResponse(Long userId, String candidateId, String email, String role,
                           String accessToken, String refreshToken) {}
