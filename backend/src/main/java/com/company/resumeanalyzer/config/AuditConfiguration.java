package com.company.resumeanalyzer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

@Configuration
public class AuditConfiguration {
    @Bean
    DateTimeProvider utcDateTimeProvider() {
        return () -> Optional.of(Instant.now().atOffset(ZoneOffset.UTC));
    }
}
