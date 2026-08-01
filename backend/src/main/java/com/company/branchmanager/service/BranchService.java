package com.company.branchmanager.service;

import com.company.branchmanager.dto.branch.AssignManagerRequest;
import com.company.branchmanager.dto.branch.BranchRequest;
import com.company.branchmanager.dto.branch.BranchResponse;
import com.company.branchmanager.entity.Branch;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.entity.UserCredential;
import com.company.branchmanager.exception.BusinessRuleException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for branches. All write operations here are ADMIN-only (that
 * rule is enforced in the controller with {@code @PreAuthorize}). Reads build a
 * rich {@link BranchResponse} with counts and revenue for the overview table.
 */
@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final WorksWithRepository worksWithRepository;
    private final UserCredentialRepository credentialRepository;

    public BranchService(BranchRepository branchRepository,
                         EmployeeRepository employeeRepository,
                         ClientRepository clientRepository,
                         WorksWithRepository worksWithRepository,
                         UserCredentialRepository credentialRepository) {
        this.branchRepository = branchRepository;
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
        this.worksWithRepository = worksWithRepository;
        this.credentialRepository = credentialRepository;
    }

    public List<BranchResponse> list() {
        return branchRepository.findAll().stream().map(this::toResponse).toList();
    }

    public BranchResponse get(Integer branchId) {
        return toResponse(findOrThrow(branchId));
    }

    @Transactional
    public BranchResponse create(BranchRequest request) {
        Branch branch = new Branch();
        branch.setBranchName(request.getBranchName());
        return toResponse(branchRepository.save(branch));
    }

    @Transactional
    public BranchResponse update(Integer branchId, BranchRequest request) {
        Branch branch = findOrThrow(branchId);
        branch.setBranchName(request.getBranchName());
        return toResponse(branchRepository.save(branch));
    }

    @Transactional
    public void delete(Integer branchId) {
        Branch branch = findOrThrow(branchId);
        branchRepository.delete(branch);
    }

    /**
     * Assign an existing employee as the branch's manager and (if the employee
     * has login credentials) promote their role to MANAGER so their next login
     * shows manager options.
     */
    @Transactional
    public BranchResponse assignManager(Integer branchId, AssignManagerRequest request) {
        Branch branch = findOrThrow(branchId);

        Employee manager = employeeRepository.findById(request.getManagerEmpId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee " + request.getManagerEmpId() + " not found."));

        // The chosen manager must belong to this branch.
        if (!branchId.equals(manager.getBranchId())) {
            throw new BusinessRuleException(
                    "The manager must be an employee of this branch.");
        }

        Integer previousMgrId = branch.getMgrId();

        branch.setMgrId(manager.getEmpId());
        branch.setMgrStartDate(request.getStartDate());
        branchRepository.save(branch);

        // If the employee already has a login, bump their role to MANAGER.
        credentialRepository.findById(manager.getEmpId()).ifPresent(cred -> {
            cred.setRole("MANAGER");
            credentialRepository.save(cred);
        });

        // Demote the previous manager if they no longer manage any branch.
        if (previousMgrId != null && !previousMgrId.equals(manager.getEmpId())) {
            demoteIfNoLongerManagingAnyBranch(previousMgrId);
        }

        return toResponse(branch);
    }

    /**
     * When a branch gets a new manager, the old one should lose the MANAGER
     * role unless they still manage another branch.
     */
    private void demoteIfNoLongerManagingAnyBranch(Integer empId) {
        if (branchRepository.countByMgrId(empId) > 0) {
            return;
        }
        credentialRepository.findById(empId).ifPresent(cred -> {
            if ("MANAGER".equals(cred.getRole())) {
                cred.setRole("EMPLOYEE");
                credentialRepository.save(cred);
            }
        });
    }

    // ---- helpers ------------------------------------------------------------

    private Branch findOrThrow(Integer branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch " + branchId + " not found."));
    }

    private BranchResponse toResponse(Branch branch) {
        String managerName = branch.getMgrId() == null ? "-"
                : employeeRepository.findById(branch.getMgrId())
                .map(e -> e.getFirstName() + " " + e.getLastName())
                .orElse("-");

        long employeeCount = employeeRepository.countByBranchId(branch.getBranchId());
        long clientCount = clientRepository.countByBranchId(branch.getBranchId());
        long revenue = worksWithRepository.totalSalesForBranch(branch.getBranchId());

        return new BranchResponse(
                branch.getBranchId(), branch.getBranchName(),
                branch.getMgrId(), managerName, branch.getMgrStartDate(),
                employeeCount, clientCount, revenue);
    }
}
