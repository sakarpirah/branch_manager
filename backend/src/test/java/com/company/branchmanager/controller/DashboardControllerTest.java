package com.company.branchmanager.controller;

import com.company.branchmanager.dto.dashboard.AdminDashboardResponse;
import com.company.branchmanager.dto.dashboard.EmployeeDashboardResponse;
import com.company.branchmanager.dto.dashboard.ManagerDashboardResponse;
import com.company.branchmanager.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UNIT tests for {@link DashboardController}, focusing on the per-role access
 * rules (each dashboard is only reachable by its own role).
 */
@SpringBootTest
@AutoConfigureMockMvc
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDashboard_okForAdmin() throws Exception {
        when(dashboardService.adminDashboard())
                .thenReturn(new AdminDashboardResponse(3, 9, 7, 565500));

        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBranches").value(3))
                .andExpect(jsonPath("$.totalSales").value(565500));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void adminDashboard_forbiddenForManager() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void managerDashboard_okForManager() throws Exception {
        when(dashboardService.managerDashboard()).thenReturn(new ManagerDashboardResponse(
                2, "Scranton", 4, 3, 500000, "Michael Scott", 282000, List.of()));

        mockMvc.perform(get("/api/dashboard/manager"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchName").value("Scranton"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeDashboard_okForEmployee() throws Exception {
        when(dashboardService.employeeDashboard()).thenReturn(new EmployeeDashboardResponse(
                105, "Stanley Hudson", 2, "Scranton", "Michael Scott", 218000, List.of()));

        mockMvc.perform(get("/api/dashboard/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Stanley Hudson"));
    }

    @Test
    void anyDashboard_unauthorizedWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isUnauthorized());
    }
}
