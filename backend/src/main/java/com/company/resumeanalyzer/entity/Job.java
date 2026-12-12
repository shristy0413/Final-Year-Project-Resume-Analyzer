package com.company.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "jobs")
@Getter @Setter @NoArgsConstructor
public class Job extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 200) private String title;
    @Lob @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Lob @Column(nullable = false, columnDefinition = "TEXT") private String requiredSkills;
    @Lob @Column(columnDefinition = "TEXT") private String preferredSkills;
    @Column(nullable = false) private Integer experienceRequired;
    @Column(nullable = false, length = 150) private String location;
    @Column(length = 100) private String salaryRange;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private JobStatus status;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(nullable = false)
    private User recruiter;
}
