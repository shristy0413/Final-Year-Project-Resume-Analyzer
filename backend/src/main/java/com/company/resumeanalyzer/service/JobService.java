package com.company.resumeanalyzer.service;

import com.company.resumeanalyzer.dto.JobRequest;
import com.company.resumeanalyzer.dto.JobResponse;
import com.company.resumeanalyzer.dto.PageResponse;
import com.company.resumeanalyzer.entity.JobStatus;

public interface JobService {
    JobResponse create(JobRequest request);
    JobResponse update(Long id, JobRequest request);
    void delete(Long id);
    JobResponse get(Long id);
    PageResponse<JobResponse> search(String title, JobStatus status, int page, int size, String sortBy, String direction);
}
