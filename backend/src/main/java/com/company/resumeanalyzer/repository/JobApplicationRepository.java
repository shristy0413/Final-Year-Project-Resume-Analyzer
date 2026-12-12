package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByCandidateId(Long candidateId);
    List<JobApplication> findByJobId(Long jobId);
    long countByJobRecruiterId(Long recruiterId);
    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);
}
