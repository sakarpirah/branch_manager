package com.company.branchmanager.service;

import com.company.branchmanager.dto.dashboard.AdminDashboardResponse;
import com.company.branchmanager.dto.dashboard.EmployeeDashboardResponse;
import com.company.branchmanager.dto.dashboard.ManagerDashboardResponse;
import com.company.branchmanager.dto.sales.SaleResponse;
import com.company.branchmanager.entity.Client;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.exception.BusinessRuleException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.*;
import com.company.branchmanager.repository.projection.EmployeeSalesView;
import com.company.branchmanager.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Builds the three role-specific dashboards using the aggregation queries in
 * {@link WorksWithRepository}. Each method only returns data the caller is
 * allowed to see.
 */
@Service
public class DashboardService {

    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final WorksWithRepository worksWithRepository;
    private final CurrentUser currentUser;

    public DashboardService(BranchRepository branchRepository,
                            EmployeeRepository employeeRepository,
                            ClientRepository clientRepository,
                            WorksWithRepository worksWithRepository,
                            CurrentUser currentUser) {
        this.branchRepository = branchRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.worksWithRepository = worksWithRepository;
        this.currentUser = currentUser;
    }

    /** Company-wide stat cards for the ADMIN dashboard. */
    public AdminDashboardResponse adminDashboard() {
        return new AdminDashboardResponse(
                branchRepository.count(),
                employeeRepository.count(),
                clientRepository.count(),
                worksWithRepository.totalCompanySales());
    }

    /** Branch-scoped stats + top performer for the MANAGER dashboard. */
    public ManagerDashboardResponse managerDashboard() {
        Integer branchId = currentUser.branchId();
        if (branchId == null) {
            throw new BusinessRuleException("You are not assigned to a branch.");
        }

        String branchName = branchRepository.findById(branchId)
                .map(b -> b.getBranchName())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found."));

        List<EmployeeSalesView> byEmployee =
                worksWithRepository.salesByEmployeeForBranch(branchId);

        String topName = "-";
        long topSales = 0;
        if (!byEmployee.isEmpty()) {
            topName = byEmployee.get(0).getEmployeeName();
            topSales = byEmployee.get(0).getTotalSales();
        }

        // A few recent sales rows for the branch to show as a feed.
        List<Integer> branchEmpIds = employeeRepository.findByBranchId(branchId)
                .stream().map(Employee::getEmpId).toList();
        List<SaleResponse> recent = worksWithRepository.findAll().stream()
                .filter(w -> branchEmpIds.contains(w.getId().getEmpId()))
                .limit(5)
                .map(this::toSale)
                .toList();

        return new ManagerDashboardResponse(
                branchId, branchName,
                employeeRepository.countByBranchId(branchId),
                clientRepository.countByBranchId(branchId),
                worksWithRepository.totalSalesForBranch(branchId),
                topName, topSales, recent);
    }

    /** Personal profile + stats for the EMPLOYEE dashboard. */
    public EmployeeDashboardResponse employeeDashboard() {
        Integer empId = currentUser.empId();
        Employee me = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));

        String supervisorName = me.getSuperId() == null ? "-"
                : employeeRepository.findById(me.getSuperId())
                .map(s -> s.getFirstName() + " " + s.getLastName()).orElse("-");

        String branchName = me.getBranchId() == null ? "-"
                : branchRepository.findById(me.getBranchId())
                .map(b -> b.getBranchName()).orElse("-");

        List<SaleResponse> recent = worksWithRepository.findByIdEmpId(empId).stream()
                .limit(5)
                .map(this::toSale)
                .toList();

        return new EmployeeDashboardResponse(
                empId, me.getFirstName() + " " + me.getLastName(),
                me.getBranchId(), branchName, supervisorName,
                worksWithRepository.totalSalesForEmployee(empId), recent);
    }

    private SaleResponse toSale(com.company.branchmanager.entity.WorksWith row) {
        Integer empId = row.getId().getEmpId();
        Integer clientId = row.getId().getClientId();
        String employeeName = employeeRepository.findById(empId)
                .map(e -> e.getFirstName() + " " + e.getLastName()).orElse("-");
        String clientName = clientRepository.findById(clientId)
                .map(Client::getClientName).orElse("-");
        return new SaleResponse(empId, employeeName, clientId, clientName,
                row.getTotalSales());
    }
}
