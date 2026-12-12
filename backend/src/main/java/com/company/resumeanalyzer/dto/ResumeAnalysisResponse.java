package com.company.resumeanalyzer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public record ResumeAnalysisResponse(Integer score, Map<String, Integer> skillScores,
                                     @JsonProperty("technicalskills") List<String> technicalSkills,
                                     @JsonProperty("softskills") List<String> softSkills,
                                     List<String> strengths, List<String> weaknesses,
                                     List<String> suggestions, String experienceSummary,
                                     String educationSummary, List<String> skillGaps) {}
