package com.company.branchmanager.dto.branch;

import java.time.LocalDate;

/**
 * Outgoing view of a branch, enriched with the manager's name and quick stats
 * the admin "branch overview table" needs.
 */
public record BranchResponse(
        Integer branchId,
        String branchName,
        Integer managerId,
        String managerName,
        LocalDate managerStartDate,
        long employeeCount,
        long clientCount,
        long totalRevenue
) {
}
