package com.company.branchmanager.dto.branch;

import jakarta.validation.constraints.NotBlank;

/**
 * Incoming body to create or update a branch (admin only).
 */
public class BranchRequest {

    @NotBlank(message = "branchName is required")
    private String branchName;

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
}
