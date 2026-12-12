package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.ai.AiProvider;
import com.company.resumeanalyzer.ai.AiProviderStrategy;
import com.company.resumeanalyzer.ai.AiStrategyFactory;
import com.company.resumeanalyzer.dto.JobMatchResponse;
import com.company.resumeanalyzer.entity.CandidateRanking;
import com.company.resumeanalyzer.entity.Job;
import com.company.resumeanalyzer.entity.Resume;
import com.company.resumeanalyzer.entity.User;
import com.company.resumeanalyzer.exception.ResourceNotFoundException;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.company.resumeanalyzer.repository.*;
import com.company.resumeanalyzer.service.JobMatcherService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobMatcherServiceImpl implements JobMatcherService {
    private final JobRepository jobs;
    private final UserRepository users;
    private final ResumeRepository resumes;
    private final JobApplicationRepository applications;
    private final CandidateRankingRepository rankings;
    private final AiStrategyFactory strategies;
    private final ObjectMapper objectMapper;
    @Value("${app.ai.provider:RULE_BASED}") private String configuredProvider;

    @Override @Transactional
    public JobMatchResponse match(Long jobId, String candidateId) {
        Job job = jobs.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        User candidate = resolveCandidate(candidateId);
        Resume resume = latestResume(candidate);
        JobMatchResponse result = strategy().matchResumeToJob(resume.getExtractedText(),
                job.getDescription() + "\nRequired skills: " + job.getRequiredSkills(),
                job.getId(), externalCandidateId(candidate));
        rankings.save(toRanking(job, candidate, result, 1));
        return result;
    }

    @Override @Transactional
    public List<JobMatchResponse> rankCandidates(Long jobId) {
        Job job = jobs.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        List<JobMatchResponse> matches = applications.findByJobId(jobId).stream()
                .map(application -> {
                    Resume resume = latestResume(application.getCandidate());
                    return strategy().matchResumeToJob(resume.getExtractedText(),
                            job.getDescription() + "\nRequired skills: " + job.getRequiredSkills(),
                            job.getId(), externalCandidateId(application.getCandidate()));
                })
                .sorted(Comparator.comparing(JobMatchResponse::matchPercentage).reversed())
                .toList();
        rankings.deleteByJobId(jobId);
        for (int i = 0; i < matches.size(); i++) {
            String candidateId = matches.get(i).candidateId();
            User candidate = resolveCandidate(candidateId);
            rankings.save(toRanking(job, candidate, matches.get(i), i + 1));
        }
        return matches;
    }

    @Override @Transactional(readOnly = true)
    public List<JobMatchResponse> getRankings(Long jobId) {
        return rankings.findByJobIdOrderByRankPositionAsc(jobId).stream()
                .map(ranking -> fromRanking(ranking)).toList();
    }

    private User resolveCandidate(String candidateId) {
        return users.findByCandidateNumber(candidateId).orElseGet(() -> {
            try {
                return users.findById(Long.parseLong(candidateId))
                        .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
            } catch (NumberFormatException ex) {
                throw new ResourceNotFoundException("Candidate not found");
            }
        });
    }
    private Resume latestResume(User candidate) {
        return resumes.findByCandidateOrderByVersionNumberDesc(candidate).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
    }
    private String externalCandidateId(User candidate) {
        return candidate.getCandidateNumber() == null ? candidate.getId().toString() : candidate.getCandidateNumber();
    }
    private AiProviderStrategy strategy() {
        try {
            return strategies.resolve(configuredProvider == null ? AiProvider.RULE_BASED : AiProvider.valueOf(configuredProvider));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("AI provider not configured:" + configuredProvider);
        }
    }
    private CandidateRanking toRanking(Job job, User candidate, JobMatchResponse result, int rank) {
        CandidateRanking entity = new CandidateRanking();
        entity.setJob(job);
        entity.setCandidate(candidate);
        entity.setMatchPercentage(result.matchPercentage());
        entity.setMatchedSkills(json(result.matchedSkills()));
        entity.setMissingSkills(json(result.missingSkills()));
        entity.setRecommendations(json(result.recommendations()));
        entity.setRankPosition(rank);
        entity.setCreatedAt(Instant.now());
        return entity;
    }
    private JobMatchResponse fromRanking(CandidateRanking ranking) {
        return new JobMatchResponse(ranking.getJob().getId(), externalCandidateId(ranking.getCandidate()),
                ranking.getMatchPercentage(), readList(ranking.getMatchedSkills()),
                readList(ranking.getMissingSkills()), readList(ranking.getRecommendations()));
    }
    private String json(Object value) {
        try { return objectMapper.writeValueAsString(value); }
        catch (JsonProcessingException ex) { throw new IllegalStateException("Unable to serialize match result", ex); }
    }
    private List<String> readList(String value) {
        try { return objectMapper.readValue(value, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)); }
        catch (Exception ex) { throw new IllegalStateException("Unable to deserialize match result", ex); }
    }
}
