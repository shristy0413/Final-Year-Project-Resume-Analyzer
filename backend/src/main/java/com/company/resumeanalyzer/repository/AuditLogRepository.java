package com.company.resumeanalyzer.repository;

import com.company.resumeanalyzer.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}
