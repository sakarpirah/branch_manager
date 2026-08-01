package com.company.branchmanager.controller;

import com.company.branchmanager.repository.WorksWithRepository;
import com.company.branchmanager.repository.projection.ClientSalesView;
import com.company.branchmanager.repository.projection.EmployeeSalesView;
import com.company.branchmanager.security.CurrentUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Reports for MANAGERS — all strictly scoped to the manager's own branch:
 * <ul>
 *   <li>sales per employee (also gives the "top performer")</li>
 *   <li>sales per client breakdown</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('MANAGER')")
public class ReportController {

    private final WorksWithRepository worksWithRepository;
    private final CurrentUser currentUser;

    public ReportController(WorksWithRepository worksWithRepository,
                            CurrentUser currentUser) {
        this.worksWithRepository = worksWithRepository;
        this.currentUser = currentUser;
    }

    @GetMapping("/sales-by-employee")
    public List<EmployeeSalesView> salesByEmployee() {
        return worksWithRepository.salesByEmployeeForBranch(currentUser.branchId());
    }

    @GetMapping("/sales-by-client")
    public List<ClientSalesView> salesByClient() {
        return worksWithRepository.salesByClientForBranch(currentUser.branchId());
    }
}
