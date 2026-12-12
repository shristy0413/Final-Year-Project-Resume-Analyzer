package com.company.resumeanalyzer.config;

import com.company.resumeanalyzer.entity.Role;
import com.company.resumeanalyzer.entity.RoleName;
import com.company.resumeanalyzer.repository.RoleRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleSeedConfiguration {
    @Bean
    ApplicationRunner seedRoles(RoleRepository roles) {
        return args -> {
            for (RoleName name : RoleName.values()) {
                if (roles.findByName(name).isEmpty()) roles.save(new Role(name));
            }
        };
    }
}
