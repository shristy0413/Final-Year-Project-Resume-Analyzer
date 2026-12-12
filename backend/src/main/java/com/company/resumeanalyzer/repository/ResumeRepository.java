package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.Resume;
import com.company.resumeanalyzer.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByCandidateOrderByVersionNumberDesc(User candidate);
    Page<Resume> findByCandidateId(Long candidateId, Pageable pageable);
    Page<Resume> findByExtractedTextContainingIgnoreCase(String query, Pageable pageable);
    long countByCandidateId(Long candidateId);
}
