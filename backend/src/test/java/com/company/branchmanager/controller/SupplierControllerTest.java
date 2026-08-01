package com.company.branchmanager.controller;

import com.company.branchmanager.dto.supplier.SupplierResponse;
import com.company.branchmanager.service.SupplierService;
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
 * UNIT tests for {@link SupplierController}. ADMIN and MANAGER only.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SupplierService supplierService;

    @Test
    @WithMockUser(roles = "MANAGER")
    void list_okForManager() throws Exception {
        when(supplierService.list()).thenReturn(List.of(
                new SupplierResponse(2, "Scranton", "Hammer Mill", "Paper")));

        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].supplierName").value("Hammer Mill"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void list_forbiddenForEmployee() throws Exception {
        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_okForAdmin() throws Exception {
        when(supplierService.create(any())).thenReturn(
                new SupplierResponse(2, "Scranton", "Uni-ball", "Writing Utensils"));
        String body = objectMapper.writeValueAsString(Map.of(
                "branchId", 2, "supplierName", "Uni-ball",
                "supplyType", "Writing Utensils"));

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supplyType").value("Writing Utensils"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void delete_okForManager_usingCompositeKey() throws Exception {
        mockMvc.perform(delete("/api/suppliers/2/Hammer Mill"))
                .andExpect(status().isNoContent());
    }
}
