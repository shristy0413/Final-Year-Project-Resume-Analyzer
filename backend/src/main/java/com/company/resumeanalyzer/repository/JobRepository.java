package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.Job;
import com.company.resumeanalyzer.entity.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
    Page<Job> findByStatusAndTitleContainingIgnoreCase(JobStatus status, String title, Pageable pageable);
    long countByRecruiterIdAndStatus(Long recruiterId, JobStatus status);
    Page<Job> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Job> findByStatus(JobStatus status, Pageable pageable);
    Page<Job> findByRecruiterId(Long recruiterId, Pageable pageable);
    long countByStatus(JobStatus status);
}
