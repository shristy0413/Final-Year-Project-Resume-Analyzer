package com.company.resumeanalyzer.ai;

import com.company.resumeanalyzer.dto.JobMatchResponse;
import com.company.resumeanalyzer.dto.ResumeAnalysisResponse;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class RuleBasedAiProviderStrategy implements AiProviderStrategy {
    private static final List<String> TECHNICAL = List.of("java", "spring", "react", "javascript", "typescript",
            "python", "sql", "aws", "docker", "kubernetes", "git", "html", "css", "node.js", "machine learning",
            "data analysis", "rest api", "microservices", "communication", "leadership", "teamwork");
    private static final List<String> SOFT = List.of("communication", "leadership", "teamwork", "problem solving",
            "adaptability", "collaboration", "time management");
    @Override public AiProvider provider() { return AiProvider.RULE_BASED; }

    @Override public ResumeAnalysisResponse analyzeResume(String text) {
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT);
        List<String> found = TECHNICAL.stream().filter(s -> contains(normalized, s)).toList();
        List<String> soft = found.stream().filter(SOFT::contains).toList();
        List<String> technical = found.stream().filter(s -> !SOFT.contains(s)).toList();
        int score = Math.min(100, 40 + found.size() * 5);
        Map<String, Integer> scores = new LinkedHashMap<>();
        found.forEach(skill -> scores.put(skill, 100));
        List<String> gaps = TECHNICAL.stream().filter(s -> !found.contains(s)).limit(5).toList();
        List<String> suggestions = gaps.isEmpty() ? List.of("Tailor your experience to the target role.")
                : List.of("Add relevant evidence for: " + String.join(", ", gaps));
        return new ResumeAnalysisResponse(score, scores, technical, soft,
                found.isEmpty() ? List.of() : List.of("Relevant skills identified: " + String.join(", ", found)),
                gaps.isEmpty() ? List.of() : List.of("Several common role skills were not detected."),
                suggestions, extractSummary(text, "experience"), extractSummary(text, "education"), gaps);
    }

    @Override public JobMatchResponse matchResumeToJob(String resumeText, String description, Long jobId, String candidateId) {
        String resume = resumeText == null ? "" : resumeText.toLowerCase(Locale.ROOT);
        List<String> required = parseSkills(description);
        if (required.isEmpty()) return new JobMatchResponse(jobId, candidateId, 65, List.of(), List.of(),
                List.of("Add required skills to the job description for a more specific match."));
        List<String> matched = required.stream().filter(skill -> contains(resume, skill)).toList();
        List<String> missing = required.stream().filter(skill -> !matched.contains(skill)).toList();
        int percentage = Math.max(25, Math.min(100, Math.round(100f * matched.size() / required.size())));
        List<String> recommendations = missing.stream().map(skill -> "Highlight relevant experience with " + skill + ".").toList();
        return new JobMatchResponse(jobId, candidateId, percentage, matched, missing, recommendations);
    }

    static List<String> parseSkills(String source) {
        if (source == null || source.isBlank()) return List.of();
        int marker = source.toLowerCase(Locale.ROOT).lastIndexOf("required skills:");
        String skillsText = marker >= 0 ? source.substring(marker + "required skills:".length()) : source;
        return Arrays.stream(skillsText.split("[,;\\n|]"))
                .map(String::trim).map(s -> s.replaceFirst("(?i)^required skills:\\s*", ""))
                .filter(s -> !s.isBlank()).map(s -> s.replaceFirst("^[•*\\-\\s]+", "").trim())
                .filter(s -> !s.isBlank()).distinct().toList();
    }
    private static boolean contains(String haystack, String needle) {
        return Pattern.compile("(?<![a-z0-9])" + Pattern.quote(needle.toLowerCase(Locale.ROOT)) + "(?![a-z0-9])")
                .matcher(haystack).find();
    }
    private static String extractSummary(String text, String section) {
        if (text == null) return "";
        var matcher = Pattern.compile("(?is)" + section + "\\s*[:\\-]?\\s*(.{0,240})").matcher(text);
        return matcher.find() ? matcher.group(1).strip() : "";
    }
}
