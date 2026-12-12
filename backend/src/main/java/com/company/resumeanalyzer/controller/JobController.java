package com.company.resumeanalyzer.controller;

import com.company.resumeanalyzer.dto.*;
import com.company.resumeanalyzer.entity.JobStatus;
import com.company.resumeanalyzer.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobService jobs;
    @PostMapping @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobResponse create(@Valid @RequestBody JobRequest request) { return jobs.create(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) { return jobs.update(id, request); }
    @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public void delete(@PathVariable Long id) { jobs.delete(id); }
    @GetMapping("/{id}") public JobResponse get(@PathVariable Long id) { return jobs.get(id); }
    @GetMapping @PreAuthorize("hasAnyRole('RECRUITER','CANDIDATE','ADMIN')")
    public PageResponse<JobResponse> search(@RequestParam(required = false) String title,
                                             @RequestParam(required = false) JobStatus status,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(defaultValue = "createdAt") String sortBy,
                                             @RequestParam(defaultValue = "desc") String direction) {
        return jobs.search(title, status, page, size, sortBy, direction);
    }
}
