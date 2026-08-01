package com.company.branchmanager.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Incoming body for {@code POST /api/auth/login}.
 *
 * <p>We log in with the employee id + password. Validation annotations reject
 * empty input before the request even reaches our service code.</p>
 */
public class LoginRequest {

    @NotNull(message = "empId is required")
    private Integer empId;

    @NotBlank(message = "password is required")
    private String password;

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
