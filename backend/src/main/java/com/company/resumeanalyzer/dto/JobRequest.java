package com.company.resumeanalyzer.dto;

import com.company.resumeanalyzer.entity.JobStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record JobRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String description,
        @JsonProperty("requiredskills") @NotBlank String requiredSkills,
        @JsonProperty("preferredskills") String preferredSkills,
        @NotNull @Min(0) Integer experienceRequired,
        @NotBlank @Size(max = 150) String location,
        @Size(max = 100) String salaryRange,
        @NotNull JobStatus status
) {}
