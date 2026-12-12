package com.company.resumeanalyzer.controller;

import com.company.resumeanalyzer.service.JobApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class JobApplicationController {
    private final JobApplicationService applications;
    @PostMapping("/jobs/{jobId}") @PreAuthorize("hasAnyRole('CANDIDATE','ADMIN')")
    public void apply(@PathVariable Long jobId) { applications.apply(jobId); }
}
