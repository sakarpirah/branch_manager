package com.company.branchmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Base class for INTEGRATION tests.
 *
 * <p>Boots the full Spring context against the in-memory H2 database (seeded by
 * schema.sql + data.sql + DataInitializer). Provides a helper to perform a real
 * login and obtain a JWT so subclasses can call secured endpoints exactly like
 * the React frontend would.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Transactional
public abstract class IntegrationTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    /** Common demo passwords (see DataInitializer). */
    protected static final String PASSWORD = "password123";
    protected static final int ADMIN_ID = 100;      // David Wallace
    protected static final int MANAGER_SCRANTON = 102; // Michael Scott
    protected static final int MANAGER_STAMFORD = 106; // Josh Porter
    protected static final int EMPLOYEE_ID = 105;   // Stanley Hudson (Scranton)

    /**
     * Log in and return the raw JWT (without the "Bearer " prefix).
     */
    protected String loginAndGetToken(int empId, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("empId", empId, "password", password));

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        return objectMapper.readTree(json).get("token").asText();
    }

    /** Convenience: build the "Bearer xxx" header value for a role's demo user. */
    protected String bearerFor(int empId) throws Exception {
        return "Bearer " + loginAndGetToken(empId, PASSWORD);
    }
}
