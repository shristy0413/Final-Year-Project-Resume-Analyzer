package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.AuthResponse;
import com.company.resumeanalyzer.dto.LoginRequest;
import com.company.resumeanalyzer.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(String refreshToken);
}
