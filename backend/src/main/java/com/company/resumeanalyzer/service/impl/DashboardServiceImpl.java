package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.dto.*;
import com.company.resumeanalyzer.entity.Resume;
import com.company.resumeanalyzer.entity.ResumeAnalysis;
import com.company.resumeanalyzer.entity.User;
import com.company.resumeanalyzer.entity.CandidateRanking;
import com.company.resumeanalyzer.repository.*;
import com.company.resumeanalyzer.util.CurrentUser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.resumeanalyzer.entity.JobStatus;
import com.company.resumeanalyzer.service.DashboardService;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final CurrentUser currentUser;
    private final ResumeRepository resumes;
    private final ResumeAnalysisRepository analyses;
    private final JobApplicationRepository applications;
    private final CandidateRankingRepository rankings;
    private final JobRepository jobs;
    private final UserRepository users;
    private final ObjectMapper objectMapper;

    @Override @Transactional(readOnly = true)
    public CandidateDashboardResponse candidate() {
        User user = currentUser.get();
        List<Resume> ownResumes = resumes.findByCandidateOrderByVersionNumberDesc(user);
        ResumeAnalysisResponse latest = ownResumes.isEmpty() ? null : analyses
                .findTopByResumeIdOrderByCreatedAtDesc(ownResumes.get(0).getId()).map(this::toResponse).orElse(null);
        List<Long> applied = applications.findByCandidateId(user.getId()).stream()
                .map(application -> application.getJob().getId()).toList();
        List<CandidateRanking> recommended = rankings.findTop5ByCandidateIdOrderByCreatedAtDesc(user.getId());
        return new CandidateDashboardResponse(latest, applied,
                recommended.stream().map(r -> r.getJob().getId()).toList(),
                recommended.stream().map(CandidateRanking::getMatchPercentage).toList());
    }
    @Override @Transactional(readOnly = true)
    public RecruiterDashboardResponse recruiter() {
        User user = currentUser.get();
        List<CandidateRanking> top = rankings.findTop10ByOrderByCreatedAtDesc();
        return new RecruiterDashboardResponse(jobs.countByRecruiterIdAndStatus(user.getId(), JobStatus.OPEN),
                top.stream().map(r -> r.getCandidate().getCandidateNumber() == null
                        ? r.getCandidate().getId().toString() : r.getCandidate().getCandidateNumber()).toList(),
                analyses.count(), applications.countByJobRecruiterId(user.getId()));
    }
    @Override @Transactional(readOnly = true)
    public AdminDashboardResponse admin() {
        return new AdminDashboardResponse(users.count(), jobs.count(), resumes.count(), "UP",
                analyses.count() + rankings.count());
    }
    private ResumeAnalysisResponse toResponse(ResumeAnalysis entity) {
        return new ResumeAnalysisResponse(entity.getScore(), readMap(entity.getSkillScores()),
                readList(entity.getTechnicalSkills()), readList(entity.getSoftSkills()),
                readList(entity.getStrengths()), readList(entity.getWeaknesses()), readList(entity.getSuggestions()),
                entity.getExperienceSummary(), entity.getEducationSummary(), readList(entity.getSkillGaps()));
    }
    private List<String> readList(String value) {
        try { return objectMapper.readValue(value, new TypeReference<>() {}); }
        catch (Exception ex) { throw new IllegalStateException("Unable to read stored analysis", ex); }
    }
    private Map<String, Integer> readMap(String value) {
        try { return objectMapper.readValue(value, new TypeReference<>() {}); }
        catch (Exception ex) { throw new IllegalStateException("Unable to read stored analysis", ex); }
    }
}
