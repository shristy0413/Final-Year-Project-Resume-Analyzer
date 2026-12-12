package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.dto.*;
import com.company.resumeanalyzer.entity.Job;
import com.company.resumeanalyzer.entity.JobStatus;
import com.company.resumeanalyzer.entity.RoleName;
import com.company.resumeanalyzer.entity.User;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.company.resumeanalyzer.exception.ResourceNotFoundException;
import com.company.resumeanalyzer.mapper.JobMapper;
import com.company.resumeanalyzer.repository.JobRepository;
import com.company.resumeanalyzer.util.CurrentUser;
import com.company.resumeanalyzer.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {
    private final JobRepository jobs;
    private final CurrentUser currentUser;
    private final JobMapper mapper;

    @Override @Transactional
    public JobResponse create(JobRequest request) {
        User user = currentUser.get();
        if (user.getRole().getName() != RoleName.RECRUITER && user.getRole().getName() != RoleName.ADMIN)
            throw new BadRequestException("Only recruiters and admins can create jobs");
        Job job = new Job();
        job.setRecruiter(user);
        mapper.update(job, request);
        return mapper.toResponse(jobs.save(job));
    }

    @Override @Transactional
    public JobResponse update(Long id, JobRequest request) {
        Job job = getEntity(id);
        verifyOwner(job);
        mapper.update(job, request);
        return mapper.toResponse(jobs.save(job));
    }

    @Override @Transactional
    public void delete(Long id) {
        Job job = getEntity(id);
        verifyOwner(job);
        jobs.delete(job);
    }

    @Override @Transactional(readOnly = true)
    public JobResponse get(Long id) { return mapper.toResponse(getEntity(id)); }

    @Override @Transactional(readOnly = true)
    public PageResponse<JobResponse> search(String title, JobStatus status, int page, int size,
                                             String sortBy, String direction) {
        Sort sort = Sort.by("desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        PageRequest pageable = PageRequest.of(page, size, sort);
        String query = title == null ? "" : title;
        var results = status != null && !query.isBlank()
                ? jobs.findByStatusAndTitleContainingIgnoreCase(status, query, pageable)
                : status != null ? jobs.findByStatus(status, pageable)
                : jobs.findByTitleContainingIgnoreCase(query, pageable);
        return PageResponse.from(results, mapper::toResponse);
    }

    private Job getEntity(Long id) {
        return jobs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }
    private void verifyOwner(Job job) {
        User requester = currentUser.get();
        if (!job.getRecruiter().getId().equals(requester.getId()))
            throw new BadRequestException("Job does not belong to requester");
    }
}
