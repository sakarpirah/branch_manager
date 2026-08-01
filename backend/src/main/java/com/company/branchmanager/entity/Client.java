package com.company.branchmanager.entity;

import jakarta.persistence.*;

/**
 * Maps to the {@code client} table. A client is owned by a branch.
 */
@Entity
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_id")
    private Integer clientId;

    @Column(name = "client_name")
    private String clientName;

    /** The branch that owns this client. May be null (matches base schema). */
    @Column(name = "branch_id")
    private Integer branchId;

    public Client() {
    }

    // ---- Getters & setters --------------------------------------------------

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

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
