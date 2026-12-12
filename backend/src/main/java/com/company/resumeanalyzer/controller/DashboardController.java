package com.company.resumeanalyzer.controller;

import com.company.resumeanalyzer.dto.*;
import com.company.resumeanalyzer.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboard;
    @GetMapping("/candidate") @PreAuthorize("hasAnyRole('CANDIDATE','ADMIN')")
    public CandidateDashboardResponse candidate() { return dashboard.candidate(); }
    @GetMapping("/recruiter") @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public RecruiterDashboardResponse recruiter() { return dashboard.recruiter(); }
    @GetMapping("/admin") @PreAuthorize("hasRole('ADMIN')")
    public AdminDashboardResponse admin() { return dashboard.admin(); }
}
