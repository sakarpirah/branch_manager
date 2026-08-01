package com.company.branchmanager.integration;

import com.company.branchmanager.IntegrationTestSupport;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * INTEGRATION tests for role-based data scoping across the whole stack
 * (controller -> service -> repository -> H2), using real JWTs.
 *
 * <p>This is where we prove the important business rules:
 * managers only see their own branch, employees only their own data, and
 * cross-branch access is blocked with 403.</p>
 */
class RoleScopingIntegrationTest extends IntegrationTestSupport {

    // ---- Admin sees everything ---------------------------------------------

    @Test
    void admin_dashboard_showsCompanyWideTotals() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin")
                        .header("Authorization", bearerFor(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBranches").value(3))
                .andExpect(jsonPath("$.totalEmployees").value(9))
                .andExpect(jsonPath("$.totalClients").value(7))
                .andExpect(jsonPath("$.totalSales").value(565500));
    }

    @Test
    void admin_canListAllBranches() throws Exception {
        mockMvc.perform(get("/api/branches")
                        .header("Authorization", bearerFor(ADMIN_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    // ---- Manager is scoped to their own branch -----------------------------

    @Test
    void manager_dashboard_isScopedToOwnBranch() throws Exception {
        mockMvc.perform(get("/api/dashboard/manager")
                        .header("Authorization", bearerFor(MANAGER_SCRANTON)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchName").value("Scranton"))
                .andExpect(jsonPath("$.branchRevenue").value(500000));
    }

    @Test
    void manager_employeeList_onlyContainsOwnBranch() throws Exception {
        // Every returned employee must have branchId = 2 (Scranton).
        mockMvc.perform(get("/api/employees")
                        .header("Authorization", bearerFor(MANAGER_SCRANTON)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].branchId", everyItem(is(2))));
    }

    @Test
    void manager_cannotAccessAnotherBranchsEmployee() throws Exception {
        // Employee 107 (Andy Bernard) belongs to Stamford (branch 3).
        mockMvc.perform(get("/api/employees/107")
                        .header("Authorization", bearerFor(MANAGER_SCRANTON)))
                .andExpect(status().isForbidden());
    }

    @Test
    void manager_cannotViewAdminDashboard() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin")
                        .header("Authorization", bearerFor(MANAGER_SCRANTON)))
                .andExpect(status().isForbidden());
    }

    // ---- Employee only sees their own data ---------------------------------

    @Test
    void employee_dashboard_showsPersonalTotal() throws Exception {
        mockMvc.perform(get("/api/dashboard/employee")
                        .header("Authorization", bearerFor(EMPLOYEE_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Stanley Hudson"))
                .andExpect(jsonPath("$.personalSalesTotal").value(218000));
    }

    @Test
    void employee_clientList_onlyContainsOwnClients() throws Exception {
        // Stanley works with clients 400, 404, 406 -> 3 clients.
        mockMvc.perform(get("/api/clients")
                        .header("Authorization", bearerFor(EMPLOYEE_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void employee_cannotAccessEmployeeManagement() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .header("Authorization", bearerFor(EMPLOYEE_ID)))
                .andExpect(status().isForbidden());
    }

    // ---- No token at all ---------------------------------------------------

    @Test
    void protectedEndpoint_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isUnauthorized());
    }

    // ---- End-to-end sale logging updates the running total -----------------

    @Test
    void employee_logSale_increasesRunningTotal() throws Exception {
        String token = bearerFor(EMPLOYEE_ID);

        String sale = objectMapper.writeValueAsString(
                Map.of("clientId", 400, "amount", 1000));

        MvcResult result = mockMvc.perform(post("/api/sales")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sale))
                .andExpect(status().isOk())
                .andReturn();

        int total = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("totalSales").asInt();
        // Stanley already had 55000 with client 400; +1000 => 56000.
        Assertions.assertThat(total).isEqualTo(56000);
    }
}
