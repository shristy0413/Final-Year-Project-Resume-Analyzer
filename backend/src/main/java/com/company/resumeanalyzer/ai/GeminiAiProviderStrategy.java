package com.company.resumeanalyzer.ai;

import com.company.resumeanalyzer.dto.JobMatchResponse;
import com.company.resumeanalyzer.dto.ResumeAnalysisResponse;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class GeminiAiProviderStrategy implements AiProviderStrategy {
    private final WebClient client;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;
    private final String baseUrl;

    public GeminiAiProviderStrategy(WebClient.Builder builder, ObjectMapper objectMapper,
                                    @Value("${app.gemini.api-key:}") String apiKey,
                                    @Value("${app.gemini.model:gemini-2.0-flash}") String model,
                                    @Value("${app.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}") String baseUrl) {
        this.client = builder.build();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl;
    }
    @Override public AiProvider provider() { return AiProvider.GEMINI; }

    @Override public ResumeAnalysisResponse analyzeResume(String text) {
        String prompt = "Analyze the resume. Return strict JSON only with fields score, skillScores, technicalSkills, "
                + "softSkills, strengths, weaknesses, suggestions, experienceSummary, educationSummary, skillGaps. "
                + "Resume:\\n" + text;
        return request(prompt, ResumeAnalysisResponse.class, "Unable to analyze resume");
    }

    @Override public JobMatchResponse matchResumeToJob(String resume, String job, Long jobId, String candidateId) {
        String prompt = "Compare resume to job. Return strict JSON only with fields matchPercentage, matchedSkills, "
                + "missingSkills, recommendations. Keep matchPercentage between 25 and 100. Resume:\\n" + resume
                + "\\nJob:\\n" + job;
        JobMatchResponse response = request(prompt, JobMatchResponse.class, "Unable to match resume to job");
        return new JobMatchResponse(jobId, candidateId, response.matchPercentage(), response.matchedSkills(),
                response.missingSkills(), response.recommendations());
    }

    private <T> T request(String prompt, Class<T> type, String error) {
        if (apiKey == null || apiKey.isBlank()) throw new BadRequestException("AI provider not configured:GEMINI");
        try {
            Map<String, Object> body = Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
            String raw = client.post().uri(baseUrl + "/models/" + model + ":generateContent?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class).block();
            var root = objectMapper.readTree(raw == null ? "" : raw);
            String answer = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
            answer = answer.replaceAll("(?s)^\\s*```(?:json)?\\s*", "").replaceAll("\\s*```\\s*$", "").trim();
            if (answer.isBlank()) throw new BadRequestException(error);
            return objectMapper.readValue(answer, type);
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException(error);
        }
    }
}
