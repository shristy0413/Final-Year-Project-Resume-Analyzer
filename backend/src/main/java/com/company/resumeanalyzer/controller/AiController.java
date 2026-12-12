package com.company.resumeanalyzer.controller;

import com.company.resumeanalyzer.dto.JobMatchResponse;
import com.company.resumeanalyzer.dto.ResumeAnalysisResponse;
import com.company.resumeanalyzer.service.AiAnalysisService;
import com.company.resumeanalyzer.service.JobMatcherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiAnalysisService analysis;
    private final JobMatcherService matcher;
    @GetMapping("/resumes/{resumeId}/analyze")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN','CANDIDATE')")
    public ResumeAnalysisResponse analyze(@PathVariable Long resumeId) { return analysis.analyze(resumeId); }
    @GetMapping("/jobs/{jobId}/candidates/{candidateId}/match")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobMatchResponse match(@PathVariable Long jobId, @PathVariable String candidateId) {
        return matcher.match(jobId, candidateId);
    }
    @GetMapping("/jobs/{jobId}/rankings")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public List<JobMatchResponse> rankings(@PathVariable Long jobId) { return matcher.rankCandidates(jobId); }
}
