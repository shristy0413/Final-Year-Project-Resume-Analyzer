package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByCandidateNumber(String candidateNumber);
    boolean existsByCandidateNumber(String candidateNumber);
    boolean existsByEmailIgnoreCase(String email);
}
