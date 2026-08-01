package com.company.branchmanager.controller;

import com.company.branchmanager.dto.branch.BranchResponse;
import com.company.branchmanager.service.BranchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UNIT tests for {@link BranchController}. Branch management is ADMIN-only.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BranchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BranchService branchService;

    private BranchResponse sample() {
        return new BranchResponse(2, "Scranton", 102, "Michael Scott",
                LocalDate.of(1992, 4, 6), 4, 3, 500000);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void list_okForAdmin() throws Exception {
        when(branchService.list()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/branches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].branchName").value("Scranton"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void list_forbiddenForManager() throws Exception {
        mockMvc.perform(get("/api/branches"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_okForAdmin() throws Exception {
        when(branchService.create(any())).thenReturn(sample());
        String body = objectMapper.writeValueAsString(Map.of("branchName", "Scranton"));

        mockMvc.perform(post("/api/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchId").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_validationFails_whenNameBlank() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("branchName", ""));

        mockMvc.perform(post("/api/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void assignManager_okForAdmin() throws Exception {
        when(branchService.assignManager(eq(2), any())).thenReturn(sample());
        String body = objectMapper.writeValueAsString(
                Map.of("managerEmpId", 102, "startDate", "1992-04-06"));

        mockMvc.perform(post("/api/branches/2/assign-manager")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.managerName").value("Michael Scott"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_okForAdmin() throws Exception {
        mockMvc.perform(delete("/api/branches/2"))
                .andExpect(status().isNoContent());
    }
}
