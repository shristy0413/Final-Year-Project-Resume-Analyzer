package com.company.resumeanalyzer.dto;

import com.company.resumeanalyzer.entity.RoleName;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 120) String password,
        @NotNull RoleName role
) {}
