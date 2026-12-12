package com.company.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
@Getter @Setter @NoArgsConstructor
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String userEmail;
    @Column(nullable = false) private String action;
    @Column(nullable = false) private String endpoint;
    @Column(nullable = false) private String method;
    private Integer statusCode;
    private String correlationId;
    @Lob @Column(columnDefinition = "TEXT") private String details;
    @Column(nullable = false) private Instant createdAt;
}
