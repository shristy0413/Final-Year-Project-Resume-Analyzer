package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.PageResponse;
import com.company.resumeanalyzer.dto.ResumeResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {
    ResumeResponse upload(MultipartFile file);
    PageResponse<ResumeResponse> list(int page, int size);
    PageResponse<ResumeResponse> search(String query, int page, int size);
}
