package com.company.resumeanalyzer;

import com.company.resumeanalyzer.entity.RoleName;
import com.company.resumeanalyzer.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RoleSeedIntegrationTest {
    @Autowired private RoleRepository roles;

    @Test
    void seedsEveryRoleAtStartup() {
        for (RoleName role : RoleName.values()) assertThat(roles.findByName(role)).isPresent();
    }
}
