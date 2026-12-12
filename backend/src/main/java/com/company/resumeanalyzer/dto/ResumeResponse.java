package com.company.resumeanalyzer.dto;

import java.time.Instant;

public record ResumeResponse(Long id, String candidateId, String fileName, String fileType,
                             Integer versionNumber, Instant uploadedAt) {}
