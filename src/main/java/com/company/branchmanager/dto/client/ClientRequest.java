package com.company.branchmanager.dto.client;

import jakarta.validation.constraints.NotBlank;

/**
 * Incoming body to create or update a client.
 */
public class ClientRequest {

    @NotBlank(message = "clientName is required")
    private String clientName;

    /**
     * Branch to assign the client to. Ignored (forced to own branch) for a
     * manager — see the service layer.
     */
    private Integer branchId;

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
}
