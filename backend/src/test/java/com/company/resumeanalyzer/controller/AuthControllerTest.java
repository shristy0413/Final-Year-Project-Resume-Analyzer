package com.company.resumeanalyzer.controller;

import com.company.resumeanalyzer.dto.AuthResponse;
import com.company.resumeanalyzer.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {
    @Test
    void loginReturnsAuthResponse() throws Exception {
        AuthService service = mock(AuthService.class);
        when(service.login(any())).thenReturn(new AuthResponse(1L, "123456", "a@example.com",
                "CANDIDATE", "access", "refresh"));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new AuthController(service)).build();

        mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                        .content("{\"email\":\"a@example.com\",\"password\":\"password-123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.candidateId").value("123456"))
                .andExpect(jsonPath("$.accessToken").value("access"));
    }
}
