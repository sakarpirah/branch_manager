package com.company.branchmanager.controller;

import com.company.branchmanager.repository.WorksWithRepository;
import com.company.branchmanager.security.CurrentUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UNIT tests for {@link ReportController}. Reports are MANAGER-only and always
 * scoped to the manager's own branch.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WorksWithRepository worksWithRepository;

    @MockBean
    private CurrentUser currentUser;

    @Test
    @WithMockUser(roles = "MANAGER")
    void salesByEmployee_okForManager() throws Exception {
        when(currentUser.branchId()).thenReturn(2);
        when(worksWithRepository.salesByEmployeeForBranch(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/reports/sales-by-employee"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void salesByClient_okForManager() throws Exception {
        when(currentUser.branchId()).thenReturn(2);
        when(worksWithRepository.salesByClientForBranch(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/reports/sales-by-client"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void reports_forbiddenForAdmin() throws Exception {
        mockMvc.perform(get("/api/reports/sales-by-employee"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void reports_forbiddenForEmployee() throws Exception {
        mockMvc.perform(get("/api/reports/sales-by-client"))
                .andExpect(status().isForbidden());
    }
}
