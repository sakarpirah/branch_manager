package com.company.branchmanager.dto.dashboard;

import com.company.branchmanager.dto.sales.SaleResponse;

import java.util.List;

/**
 * Stats + highlights for the MANAGER branch dashboard.
 */
public record ManagerDashboardResponse(
        Integer branchId,
        String branchName,
        long employeeCount,
        long clientCount,
        long branchRevenue,
        String topEmployeeName,
        long topEmployeeSales,
        List<SaleResponse> recentSales
) {
}
