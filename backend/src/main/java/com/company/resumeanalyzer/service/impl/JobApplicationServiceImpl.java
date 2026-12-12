package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.entity.*;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.company.resumeanalyzer.exception.ResourceNotFoundException;
import com.company.resumeanalyzer.repository.JobApplicationRepository;
import com.company.resumeanalyzer.repository.JobRepository;
import com.company.resumeanalyzer.util.CurrentUser;
import com.company.resumeanalyzer.service.JobApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JobApplicationServiceImpl implements JobApplicationService {
    private final JobApplicationRepository applications;
    private final JobRepository jobs;
    private final CurrentUser currentUser;

    @Override @Transactional
    public void apply(Long jobId) {
        User candidate = currentUser.get();
        if (candidate.getRole().getName() != RoleName.CANDIDATE)
            throw new BadRequestException("Only candidates can apply");
        Job job = jobs.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (applications.existsByJobIdAndCandidateId(jobId, candidate.getId()))
            throw new BadRequestException("Candidate has already applied to this job");
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedAt(Instant.now());
        applications.save(application);
    }
}
