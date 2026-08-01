package com.company.branchmanager.controller;

import com.company.branchmanager.dto.sales.SaleResponse;
import com.company.branchmanager.service.SalesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UNIT tests for {@link SalesController}. Any authenticated role may use it
 * (the service scopes behaviour).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SalesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SalesService salesService;

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void list_okForEmployee() throws Exception {
        when(salesService.list()).thenReturn(List.of(
                new SaleResponse(105, "Stanley Hudson", 400, "Dunmore Highschool", 55000)));

        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalSales").value(55000));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void logSale_okForEmployee() throws Exception {
        when(salesService.logSale(any())).thenReturn(
                new SaleResponse(105, "Stanley Hudson", 400, "Dunmore Highschool", 60000));
        String body = objectMapper.writeValueAsString(
                Map.of("clientId", 400, "amount", 5000));

        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSales").value(60000));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void logSale_validationFails_whenAmountNotPositive() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("clientId", 400, "amount", 0));

        mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void list_unauthorizedWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isUnauthorized());
    }
}
