package com.company.branchmanager.controller;

import com.company.branchmanager.dto.dashboard.AdminDashboardResponse;
import com.company.branchmanager.dto.dashboard.EmployeeDashboardResponse;
import com.company.branchmanager.dto.dashboard.ManagerDashboardResponse;
import com.company.branchmanager.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dashboard endpoints — one per role. The @PreAuthorize annotations make sure,
 * e.g., only an ADMIN can hit the admin dashboard.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public AdminDashboardResponse admin() {
        return dashboardService.adminDashboard();
    }

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/manager")
    public ManagerDashboardResponse manager() {
        return dashboardService.managerDashboard();
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/employee")
    public EmployeeDashboardResponse employee() {
        return dashboardService.employeeDashboard();
    }
}
