package com.company.resumeanalyzer.dto;

import com.company.resumeanalyzer.entity.JobStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record JobResponse(Long id, String title, String description,
                          @JsonProperty("requiredskills") String requiredSkills,
                          @JsonProperty("preferredskills") String preferredSkills, Integer experienceRequired, String location,
                          String salaryRange, JobStatus status, Long recruiterId,
                          Instant createdAt, Instant updatedAt) {}
