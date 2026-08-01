package com.company.branchmanager.entity;

import jakarta.persistence.*;

/**
 * Maps to the {@code branch_supplier} table. Each row is a supplier for a
 * branch, plus what they supply. Primary key = branch_id + supplier_name.
 */
@Entity
@Table(name = "branch_supplier")
public class BranchSupplier {

    @EmbeddedId
    private BranchSupplierId id;

    @Column(name = "supply_type")
    private String supplyType;

    public BranchSupplier() {
    }

    public BranchSupplier(BranchSupplierId id, String supplyType) {
        this.id = id;
        this.supplyType = supplyType;
    }

    public BranchSupplierId getId() {
        return id;
    }

    public void setId(BranchSupplierId id) {
        this.id = id;
    }

    public String getSupplyType() {
        return supplyType;
    }

    public void setSupplyType(String supplyType) {
        this.supplyType = supplyType;
    }
}
