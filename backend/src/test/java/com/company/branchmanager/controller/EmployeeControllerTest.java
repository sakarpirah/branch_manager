package com.company.branchmanager.controller;

import com.company.branchmanager.dto.employee.EmployeeResponse;
import com.company.branchmanager.service.EmployeeService;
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
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * UNIT tests for {@link EmployeeController}. Access is ADMIN or MANAGER only.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private EmployeeResponse sample() {
        return new EmployeeResponse(105, "Stanley", "Hudson",
                LocalDate.of(1958, 2, 19), "M", 69000, 102, "Michael Scott",
                2, "Scranton");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void list_okForAdmin() throws Exception {
        when(employeeService.list()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lastName").value("Hudson"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void list_okForManager() throws Exception {
        when(employeeService.list()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void list_forbiddenForEmployee() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_okForAdmin() throws Exception {
        when(employeeService.create(any())).thenReturn(sample());

        Map<String, Object> req = new HashMap<>();
        req.put("firstName", "Stanley");
        req.put("lastName", "Hudson");
        req.put("sex", "M");
        req.put("salary", 69000);
        req.put("branchId", 2);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.empId").value(105));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_validationFails_whenNamesMissing() throws Exception {
        Map<String, Object> req = new HashMap<>();
        req.put("sex", "M");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void delete_okForManager() throws Exception {
        mockMvc.perform(delete("/api/employees/105"))
                .andExpect(status().isNoContent());
    }
}
