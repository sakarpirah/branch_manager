package com.company.branchmanager.dto.client;

import jakarta.validation.constraints.NotBlank;

/**
 * Incoming body to create or update a client.
 */
public class ClientRequest {

    @NotBlank(message = "clientName is required")
    private String clientName;

    /**
     * Branch to assign the client to. Only used internally; managers always
     * create clients under their own branch.
     */
    private Integer branchId;

    /**
     * Employee to assign this client to (creates a works_with row). Required
     * when a manager creates a client.
     */
    private Integer employeeEmpId;

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }

    public Integer getEmployeeEmpId() {
        return employeeEmpId;
    }

    public void setEmployeeEmpId(Integer employeeEmpId) {
        this.employeeEmpId = employeeEmpId;
    }
}
