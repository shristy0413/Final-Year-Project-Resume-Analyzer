package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.ResumeAnalysisResponse;

public interface AiAnalysisService {
    ResumeAnalysisResponse analyze(Long resumeId);
}
