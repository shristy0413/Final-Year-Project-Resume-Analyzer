package com.company.resumeanalyzer.ai;

import com.company.resumeanalyzer.dto.JobMatchResponse;
import com.company.resumeanalyzer.dto.ResumeAnalysisResponse;

public interface AiProviderStrategy {
    AiProvider provider();
    ResumeAnalysisResponse analyzeResume(String resumeText);
    JobMatchResponse matchResumeToJob(String resumeText, String jobDescription, Long jobId, String candidateId);
}
