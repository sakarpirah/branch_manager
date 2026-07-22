package com.company.branchmanager.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key for {@link BranchSupplier} (branch_id + supplier_name).
 */
@Embeddable
public class BranchSupplierId implements Serializable {

    @Column(name = "branch_id")
    private Integer branchId;

    @Column(name = "supplier_name")
    private String supplierName;

    public BranchSupplierId() {
    }

    public BranchSupplierId(Integer branchId, String supplierName) {
        this.branchId = branchId;
        this.supplierName = supplierName;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BranchSupplierId)) return false;
        BranchSupplierId that = (BranchSupplierId) o;
        return Objects.equals(branchId, that.branchId)
                && Objects.equals(supplierName, that.supplierName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branchId, supplierName);
    }
}
