package com.company.resumeanalyzer.dto;

import com.company.resumeanalyzer.entity.JobStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DtoContractTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void acceptsSpecifiedJobSkillFieldNames() throws Exception {
        JobRequest request = mapper.readValue("""
                {"title":"Engineer","description":"Build software","requiredskills":"Java, Spring",
                 "preferredskills":"AWS","experienceRequired":2,"location":"Remote","salaryRange":"100k","status":"OPEN"}
                """, JobRequest.class);
        assertEquals("Java, Spring", request.requiredSkills());
        assertEquals("AWS", request.preferredSkills());
    }

    @Test
    void serializesResponseFieldsWithSpecifiedNames() {
        JobResponse job = new JobResponse(1L, "Engineer", "Description", "Java", "AWS", 2,
                "Remote", "100k", JobStatus.OPEN, 3L, Instant.EPOCH, Instant.EPOCH);
        ResumeAnalysisResponse analysis = new ResumeAnalysisResponse(80, Map.of(), List.of("Java"),
                List.of("Teamwork"), List.of(), List.of(), List.of(), "", "", List.of());
        JobMatchResponse match = new JobMatchResponse(1L, "123456", 80,
                List.of("Java"), List.of("AWS"), List.of());

        assertEquals("Java", mapper.valueToTree(job).get("requiredskills").asText());
        assertEquals("Java", mapper.valueToTree(analysis).get("technicalskills").get(0).asText());
        assertEquals("Java", mapper.valueToTree(match).get("matchedskills").get(0).asText());
        assertNull(mapper.valueToTree(match).get("matchedSkills"));
    }
}
