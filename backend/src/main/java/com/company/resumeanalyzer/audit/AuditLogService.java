package com.company.resumeanalyzer.audit;

import com.company.resumeanalyzer.entity.AuditLog;
import com.company.resumeanalyzer.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final AuditLogRepository repository;
    @Transactional
    public void record(String email, String action, String endpoint, String method, int status, String details) {
        AuditLog log = new AuditLog();
        log.setUserEmail(email);
        log.setAction(action);
        log.setEndpoint(endpoint);
        log.setMethod(method);
        log.setStatusCode(status);
        log.setCorrelationId(MDC.get("correlationId"));
        log.setDetails(details);
        log.setCreatedAt(Instant.now());
        repository.save(log);
    }
}
