package com.company.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "resumes")
@Getter @Setter @NoArgsConstructor
public class Resume {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(nullable = false)
    private User candidate;
    @Column(nullable = false) private String fileName;
    @Column(nullable = false) private String fileType;
    @Lob @Column(columnDefinition = "TEXT", nullable = false) private String extractedText;
    @Column(nullable = false) private Integer versionNumber;
    @Column(nullable = false) private Instant uploadedAt;
}
