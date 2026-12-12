package com.company.resumeanalyzer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AdminDashboardResponse(long usersCount, long jobsCount, long resumesCount,
                                     @JsonProperty("systemhealth") String systemHealth, long aiUsageMetrics) {}
