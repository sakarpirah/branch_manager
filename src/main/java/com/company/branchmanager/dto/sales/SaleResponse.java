package com.company.branchmanager.dto.sales;

/**
 * Outgoing view of a sales row (who sold how much to which client).
 */
public record SaleResponse(
        Integer empId,
        String employeeName,
        Integer clientId,
        String clientName,
        Integer totalSales
) {
}
