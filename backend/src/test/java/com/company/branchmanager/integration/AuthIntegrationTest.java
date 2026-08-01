package com.company.branchmanager.integration;

import com.company.branchmanager.IntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * INTEGRATION tests for the authentication flow, exercising the real security
 * stack (BCrypt check + JWT issue) against the seeded H2 database.
 */
class AuthIntegrationTest extends IntegrationTestSupport {

    @Test
    void login_succeeds_forSeededAdmin() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("empId", ADMIN_ID, "password", PASSWORD));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.fullName").value("David Wallace"));
    }

    @Test
    void login_fails_withWrongPassword() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("empId", ADMIN_ID, "password", "wrong-password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_thenLogin_forBrandNewEmployee() throws Exception {
        String adminToken = "Bearer " + loginAndGetToken(ADMIN_ID, PASSWORD);

        // 1) Admin creates a fresh employee (who has no login yet).
        String newEmp = objectMapper.writeValueAsString(Map.of(
                "firstName", "Pam", "lastName", "Beesly",
                "sex", "F", "salary", 52000, "branchId", 2));

        MvcResult created = mockMvc.perform(post("/api/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newEmp))
                .andExpect(status().isOk())
                .andReturn();

        int newEmpId = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("empId").asInt();

        // 2) Admin registers login credentials for that employee.
        String register = objectMapper.writeValueAsString(Map.of(
                "empId", newEmpId, "password", "pamsecret", "role", "EMPLOYEE"));

        mockMvc.perform(post("/api/auth/register")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register))
                .andExpect(status().isOk());

        // 3) The new employee can now log in.
        String login = objectMapper.writeValueAsString(
                Map.of("empId", newEmpId, "password", "pamsecret"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }
}
