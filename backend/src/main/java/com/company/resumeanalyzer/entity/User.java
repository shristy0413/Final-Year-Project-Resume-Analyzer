package com.company.resumeanalyzer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String firstName;
    @Column(nullable = false, length = 100) private String lastName;
    @Column(nullable = false, unique = true, length = 150) private String email;
    @Column(nullable = false) private String password;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(nullable = false)
    private Role role;
    @Column(unique = true) private String candidateNumber;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;
}
