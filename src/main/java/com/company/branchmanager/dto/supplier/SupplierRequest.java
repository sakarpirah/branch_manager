package com.company.branchmanager.dto.supplier;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Incoming body to create a supplier for a branch.
 */
public class SupplierRequest {

    /** Branch to attach the supplier to (forced to own branch for managers). */
    private Integer branchId;

    @NotBlank(message = "supplierName is required")
    private String supplierName;

    @NotBlank(message = "supplyType is required")
    private String supplyType;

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

    public String getSupplyType() {
        return supplyType;
    }

    public void setSupplyType(String supplyType) {
        this.supplyType = supplyType;
    }
}
