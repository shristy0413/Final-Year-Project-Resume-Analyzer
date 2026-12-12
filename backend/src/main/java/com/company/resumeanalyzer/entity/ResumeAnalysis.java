package com.company.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "resume_analyses")
@Getter @Setter @NoArgsConstructor
public class ResumeAnalysis {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(nullable = false)
    private Resume resume;
    private Integer score;
    @Lob @Column(columnDefinition = "TEXT") private String skillScores;
    @Lob @Column(columnDefinition = "TEXT") private String technicalSkills;
    @Lob @Column(columnDefinition = "TEXT") private String softSkills;
    @Lob @Column(columnDefinition = "TEXT") private String strengths;
    @Lob @Column(columnDefinition = "TEXT") private String weaknesses;
    @Lob @Column(columnDefinition = "TEXT") private String suggestions;
    @Lob @Column(columnDefinition = "TEXT") private String experienceSummary;
    @Lob @Column(columnDefinition = "TEXT") private String educationSummary;
    @Lob @Column(columnDefinition = "TEXT") private String skillGaps;
    @Column(nullable = false) private Instant createdAt;
}
