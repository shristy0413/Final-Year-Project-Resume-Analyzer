package com.company.resumeanalyzer.util;

import com.company.resumeanalyzer.entity.User;
import com.company.resumeanalyzer.exception.UnauthorizedException;
import com.company.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUser {
    private final UserRepository users;
    public User get() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw new UnauthorizedException("Unauthorized");
        return users.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Unauthorized"));
    }
}
