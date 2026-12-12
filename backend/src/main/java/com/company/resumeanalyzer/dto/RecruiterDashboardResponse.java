package com.company.resumeanalyzer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record RecruiterDashboardResponse(long openPositions,
                                         @JsonProperty("topcandidateIds") List<String> topCandidateIds,
                                         long totalAnalyses, long totalApplications) {}
