package com.company.resumeanalyzer.dto;

import java.util.List;

public record CandidateDashboardResponse(ResumeAnalysisResponse latestResumeAnalysis,
                                         List<Long> appliedJobs, List<Long> recommendedJobs,
                                         List<Integer> matchPercentages) {}
