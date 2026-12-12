package com.company.resumeanalyzer.mapper;

import com.company.resumeanalyzer.dto.ResumeResponse;
import com.company.resumeanalyzer.entity.Resume;
import org.springframework.stereotype.Component;

@Component
public class ResumeMapper {
    public ResumeResponse toResponse(Resume resume) {
        String candidateId = resume.getCandidate().getCandidateNumber() == null
                ? resume.getCandidate().getId().toString() : resume.getCandidate().getCandidateNumber();
        return new ResumeResponse(resume.getId(), candidateId, resume.getFileName(), resume.getFileType(),
                resume.getVersionNumber(), resume.getUploadedAt());
    }
}
