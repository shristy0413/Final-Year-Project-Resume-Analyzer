package com.company.resumeanalyzer.controller;

import com.company.resumeanalyzer.dto.PageResponse;
import com.company.resumeanalyzer.dto.ResumeResponse;
import com.company.resumeanalyzer.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
public class ResumeController {
    private final ResumeService resumes;
    @PostMapping @PreAuthorize("hasAnyRole('CANDIDATE','ADMIN')")
    public ResumeResponse upload(@RequestPart("file") MultipartFile file) { return resumes.upload(file); }
    @GetMapping @PreAuthorize("hasAnyRole('CANDIDATE','ADMIN')")
    public PageResponse<ResumeResponse> list(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return resumes.list(page, size);
    }
    @GetMapping("/search") @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public PageResponse<ResumeResponse> search(@RequestParam(required = false) String query,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return resumes.search(query, page, size);
    }
}
