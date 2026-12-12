package com.company.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "candidate_rankings")
@Getter @Setter @NoArgsConstructor
public class CandidateRanking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(nullable = false) private Job job;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(nullable = false) private User candidate;
    private Integer matchPercentage;
    @Lob @Column(columnDefinition = "TEXT") private String matchedSkills;
    @Lob @Column(columnDefinition = "TEXT") private String missingSkills;
    @Lob @Column(columnDefinition = "TEXT") private String recommendations;
    private Integer rankPosition;
    @Column(nullable = false) private Instant createdAt;
}
