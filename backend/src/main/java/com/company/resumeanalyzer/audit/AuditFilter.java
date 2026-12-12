package com.company.resumeanalyzer.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class AuditFilter extends OncePerRequestFilter {
    private final AuditLogService auditLogService;
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        try { chain.doFilter(request, response); }
        finally {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Object requestEmail = request.getAttribute("authenticatedEmail");
            String email = requestEmail instanceof String value ? value
                    : auth != null && auth.isAuthenticated() ? auth.getName() : null;
            auditLogService.record(email, "HTTP_REQUEST", request.getRequestURI(), request.getMethod(),
                    response.getStatus(), "request completed");
        }
    }
}
