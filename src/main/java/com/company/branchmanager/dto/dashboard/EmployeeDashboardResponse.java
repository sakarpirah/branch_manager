package com.company.branchmanager.dto.dashboard;

import com.company.branchmanager.dto.sales.SaleResponse;

import java.util.List;

/**
 * Profile + personal stats for the EMPLOYEE dashboard.
 */
public record EmployeeDashboardResponse(
        Integer empId,
        String fullName,
        Integer branchId,
        String branchName,
        String supervisorName,
        long personalSalesTotal,
        List<SaleResponse> recentSales
) {
}
