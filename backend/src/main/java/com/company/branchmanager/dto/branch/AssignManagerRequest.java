package com.company.branchmanager.dto.branch;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Incoming body for assigning a manager to a branch (admin only).
 */
public class AssignManagerRequest {

    @NotNull(message = "managerEmpId is required")
    private Integer managerEmpId;

    @NotNull(message = "startDate is required")
    private LocalDate startDate;

    public Integer getManagerEmpId() {
        return managerEmpId;
    }

    public void setManagerEmpId(Integer managerEmpId) {
        this.managerEmpId = managerEmpId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
}
