package com.company.branchmanager.controller;

import com.company.branchmanager.dto.client.ClientResponse;
import com.company.branchmanager.service.ClientService;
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
 * UNIT tests for {@link ClientController}. All roles may read (scoped in the
 * service); only MANAGER may write. Admin is read-only.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientService clientService;

    private ClientResponse sample() {
        return new ClientResponse(400, "Dunmore Highschool", 2, "Scranton", 55000);
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void list_okForEmployee() throws Exception {
        when(clientService.list()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientName").value("Dunmore Highschool"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_forbiddenForAdmin() throws Exception {
        when(clientService.create(any())).thenReturn(sample());
        String body = objectMapper.writeValueAsString(
                Map.of("clientName", "Dunmore Highschool", "employeeEmpId", 103));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void create_okForManager() throws Exception {
        when(clientService.create(any())).thenReturn(sample());
        String body = objectMapper.writeValueAsString(
                Map.of("clientName", "Dunmore Highschool", "employeeEmpId", 103));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(400));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_forbiddenForEmployee() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("clientName", "New Client"));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_forbiddenForAdmin() throws Exception {
        mockMvc.perform(delete("/api/clients/400"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void delete_okForManager() throws Exception {
        mockMvc.perform(delete("/api/clients/400"))
                .andExpect(status().isNoContent());
    }
}
