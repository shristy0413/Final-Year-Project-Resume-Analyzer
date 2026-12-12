package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.CandidateRanking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateRankingRepository extends JpaRepository<CandidateRanking, Long> {
    List<CandidateRanking> findByJobIdOrderByRankPositionAsc(Long jobId);
    List<CandidateRanking> findByCandidateIdOrderByCreatedAtDesc(Long candidateId);
    List<CandidateRanking> findTop5ByCandidateIdOrderByCreatedAtDesc(Long candidateId);
    List<CandidateRanking> findTop10ByOrderByCreatedAtDesc();
    void deleteByJobId(Long jobId);
    long count();
}
