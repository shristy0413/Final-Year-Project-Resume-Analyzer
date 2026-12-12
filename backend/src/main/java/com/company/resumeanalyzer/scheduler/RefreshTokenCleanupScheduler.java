package com.company.resumeanalyzer.scheduler;

import com.company.resumeanalyzer.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupScheduler {
    private static final Logger log = LoggerFactory.getLogger(RefreshTokenCleanupScheduler.class);
    private final RefreshTokenRepository tokens;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanup() {
        long deleted = tokens.deleteByRevokedTrueOrExpiresAtBefore(Instant.now());
        if (deleted > 0) log.info("Deleted {} expired or revoked refresh tokens", deleted);
    }
}
