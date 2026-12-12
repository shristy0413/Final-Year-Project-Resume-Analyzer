package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.AdminDashboardResponse;
import com.company.resumeanalyzer.dto.CandidateDashboardResponse;
import com.company.resumeanalyzer.dto.RecruiterDashboardResponse;

public interface DashboardService {
    CandidateDashboardResponse candidate();
    RecruiterDashboardResponse recruiter();
    AdminDashboardResponse admin();
}
