package com.company.branchmanager.controller;

import com.company.branchmanager.dto.auth.LoginResponse;
import com.company.branchmanager.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UNIT tests for {@link AuthController}. The AuthService is mocked, so these
 * tests focus purely on: request mapping, JSON (de)serialization, validation,
 * and the role rule on /register.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    void login_returnsToken_forValidRequest() throws Exception {
        when(authService.login(any())).thenReturn(new LoginResponse(
                "fake.jwt.token", "Bearer", 100, "David Wallace", "ADMIN", 1));

        String body = objectMapper.writeValueAsString(
                Map.of("empId", 100, "password", "password123"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake.jwt.token"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void login_returns400_whenFieldsMissing() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("empId", 100)); // no password

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void register_allowedForAdmin() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("empId", 200, "password", "secret123", "role", "EMPLOYEE"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void register_forbiddenForNonAdmin() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("empId", 200, "password", "secret123", "role", "EMPLOYEE"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }
}
