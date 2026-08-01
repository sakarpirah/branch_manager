package com.company.branchmanager.service;

import com.company.branchmanager.dto.sales.SaleRequest;
import com.company.branchmanager.dto.sales.SaleResponse;
import com.company.branchmanager.entity.Client;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.entity.WorksWith;
import com.company.branchmanager.entity.WorksWithId;
import com.company.branchmanager.exception.AccessDeniedOwnershipException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.ClientRepository;
import com.company.branchmanager.repository.EmployeeRepository;
import com.company.branchmanager.repository.WorksWithRepository;
import com.company.branchmanager.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for sales (the {@code works_with} table).
 *
 * <ul>
 *   <li>EMPLOYEE: logs sales only for THEMSELVES and only for clients they
 *       already work with.</li>
 *   <li>MANAGER: records/edits sales for anyone on their branch's team.</li>
 *   <li>ADMIN: full access.</li>
 * </ul>
 *
 * <p>Logging a sale ADDS to the running total for that employee/client pair
 * (creating the row the first time).</p>
 */
@Service
public class SalesService {

    private final WorksWithRepository worksWithRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final CurrentUser currentUser;

    public SalesService(WorksWithRepository worksWithRepository,
                        EmployeeRepository employeeRepository,
                        ClientRepository clientRepository,
                        CurrentUser currentUser) {
        this.worksWithRepository = worksWithRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.currentUser = currentUser;
    }

    /** List sales rows scoped by role. */
    public List<SaleResponse> list() {
        List<WorksWith> rows;
        if (currentUser.isAdmin()) {
            rows = worksWithRepository.findAll();
        } else if (currentUser.isManager()) {
            // All sales made by employees of the manager's branch.
            List<Integer> branchEmpIds = employeeRepository
                    .findByBranchId(currentUser.branchId())
                    .stream().map(Employee::getEmpId).toList();
            rows = worksWithRepository.findAll().stream()
                    .filter(w -> branchEmpIds.contains(w.getId().getEmpId()))
                    .toList();
        } else {
            rows = worksWithRepository.findByIdEmpId(currentUser.empId());
        }
        return rows.stream().map(this::toResponse).toList();
    }

    /**
     * Log/record a sale. Returns the updated running total row.
     */
    @Transactional
    public SaleResponse logSale(SaleRequest request) {
        // Decide which employee the sale belongs to.
        Integer sellerId = resolveSellerId(request);

        Employee seller = employeeRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee " + sellerId + " not found."));
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client " + request.getClientId() + " not found."));

        assertCanLog(seller, client);

        WorksWithId id = new WorksWithId(sellerId, client.getClientId());
        WorksWith row = worksWithRepository.findById(id)
                .orElse(new WorksWith(id, 0));
        row.setTotalSales(row.getTotalSales() + request.getAmount());

        return toResponse(worksWithRepository.save(row));
    }

    // ---- helpers ------------------------------------------------------------

    private Integer resolveSellerId(SaleRequest request) {
        // Employees always log for themselves.
        if (!currentUser.isAdmin() && !currentUser.isManager()) {
            return currentUser.empId();
        }
        // Admin/Manager may specify the seller; default to themselves.
        return request.getEmpId() != null ? request.getEmpId() : currentUser.empId();
    }

    private void assertCanLog(Employee seller, Client client) {
        if (currentUser.isAdmin()) {
            return;
        }
        if (currentUser.isManager()) {
            // Seller and client must belong to the manager's branch.
            if (!currentUser.branchId().equals(seller.getBranchId())
                    || !currentUser.branchId().equals(client.getBranchId())) {
                throw new AccessDeniedOwnershipException(
                        "Managers can only record sales within their own branch.");
            }
            return;
        }
        // Employee: can only log against clients they already work with.
        boolean linked = worksWithRepository.findByIdEmpId(currentUser.empId())
                .stream()
                .anyMatch(w -> w.getId().getClientId().equals(client.getClientId()));
        if (!linked) {
            throw new AccessDeniedOwnershipException(
                    "You can only log sales for clients you already work with.");
        }
    }

    private SaleResponse toResponse(WorksWith row) {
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
