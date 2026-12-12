package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.JobMatchResponse;
import java.util.List;

public interface JobMatcherService {
    JobMatchResponse match(Long jobId, String candidateId);
    List<JobMatchResponse> rankCandidates(Long jobId);
    List<JobMatchResponse> getRankings(Long jobId);
}
