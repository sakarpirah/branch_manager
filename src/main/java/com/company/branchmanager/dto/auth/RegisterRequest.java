package com.company.branchmanager.dto.auth;

import com.company.branchmanager.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Incoming body for {@code POST /api/auth/register}.
 *
 * <p>In this system an admin registers a login for an EXISTING employee (the
 * employee record is created via the employee endpoints first). We therefore
 * take the employee id, the desired password, and the role to grant.</p>
 */
public class RegisterRequest {

    @NotNull(message = "empId is required")
    private Integer empId;

    @NotBlank(message = "password is required")
    private String password;

    @NotNull(message = "role is required (ADMIN, MANAGER or EMPLOYEE)")
    private Role role;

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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
