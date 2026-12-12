package com.company.resumeanalyzer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record JobMatchResponse(Long jobId, String candidateId, Integer matchPercentage,
                               @JsonProperty("matchedskills") List<String> matchedSkills,
                               @JsonProperty("missingskills") List<String> missingSkills,
                               List<String> recommendations) {}
