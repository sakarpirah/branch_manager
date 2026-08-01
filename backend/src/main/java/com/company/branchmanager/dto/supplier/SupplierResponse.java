package com.company.branchmanager.dto.supplier;

/**
 * Outgoing view of a branch supplier.
 */
public record SupplierResponse(
        Integer branchId,
        String branchName,
        String supplierName,
        String supplyType
) {
}
