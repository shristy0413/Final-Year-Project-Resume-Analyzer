package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.ai.*;
import com.company.resumeanalyzer.dto.ResumeAnalysisResponse;
import com.company.resumeanalyzer.entity.Resume;
import com.company.resumeanalyzer.entity.ResumeAnalysis;
import com.company.resumeanalyzer.exception.ResourceNotFoundException;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.company.resumeanalyzer.repository.ResumeAnalysisRepository;
import com.company.resumeanalyzer.repository.ResumeRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AiAnalysisService implements com.company.resumeanalyzer.service.AiAnalysisService {
    private final ResumeRepository resumes;
    private final ResumeAnalysisRepository analyses;
    private final AiStrategyFactory strategies;
    private final ObjectMapper objectMapper;
    @Value("${app.ai.provider:RULE_BASED}") private String configuredProvider;

    @Override @Transactional
    public ResumeAnalysisResponse analyze(Long resumeId) {
        Resume resume = resumes.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        ResumeAnalysisResponse response = strategy().analyzeResume(resume.getExtractedText());
        ResumeAnalysis entity = new ResumeAnalysis();
        entity.setResume(resume);
        entity.setScore(response.score());
        entity.setSkillScores(json(response.skillScores()));
        entity.setTechnicalSkills(json(response.technicalSkills()));
        entity.setSoftSkills(json(response.softSkills()));
        entity.setStrengths(json(response.strengths()));
        entity.setWeaknesses(json(response.weaknesses()));
        entity.setSuggestions(json(response.suggestions()));
        entity.setExperienceSummary(response.experienceSummary());
        entity.setEducationSummary(response.educationSummary());
        entity.setSkillGaps(json(response.skillGaps()));
        entity.setCreatedAt(Instant.now());
        analyses.save(entity);
        return response;
    }
    private AiProviderStrategy strategy() {
        AiProvider provider;
        try {
            provider = configuredProvider == null ? AiProvider.RULE_BASED : AiProvider.valueOf(configuredProvider);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("AI provider not configured:" + configuredProvider);
        }
        return strategies.resolve(provider);
    }
    private String json(Object value) {
        try { return objectMapper.writeValueAsString(value); }
        catch (JsonProcessingException ex) { throw new IllegalStateException("Unable to serialize AI result", ex); }
    }
}
