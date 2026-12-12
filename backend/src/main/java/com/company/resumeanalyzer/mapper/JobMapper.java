package com.company.resumeanalyzer.mapper;

import com.company.resumeanalyzer.dto.JobRequest;
import com.company.resumeanalyzer.dto.JobResponse;
import com.company.resumeanalyzer.entity.Job;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {
    public void update(Job job, JobRequest request) {
        job.setTitle(request.title());
        job.setDescription(request.description());
        job.setRequiredSkills(request.requiredSkills());
        job.setPreferredSkills(request.preferredSkills());
        job.setExperienceRequired(request.experienceRequired());
        job.setLocation(request.location());
        job.setSalaryRange(request.salaryRange());
        job.setStatus(request.status());
    }
    public JobResponse toResponse(Job job) {
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getRequiredSkills(),
                job.getPreferredSkills(), job.getExperienceRequired(), job.getLocation(), job.getSalaryRange(),
                job.getStatus(), job.getRecruiter().getId(), job.getCreatedAt(), job.getUpdatedAt());
    }
}
