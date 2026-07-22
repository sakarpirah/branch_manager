package com.company.branchmanager.dto.dashboard;

/**
 * The four "stat cards" plus revenue for the ADMIN company dashboard.
 */
public record AdminDashboardResponse(
        long totalBranches,
        long totalEmployees,
        long totalClients,
        long totalSales
) {
}
