package com.company.branchmanager.service;

import com.company.branchmanager.dto.employee.EmployeeRequest;
import com.company.branchmanager.dto.employee.EmployeeResponse;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.exception.AccessDeniedOwnershipException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.EmployeeRepository;
import com.company.branchmanager.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for employees, including role-based data scoping:
 * <ul>
 *   <li>ADMIN sees/edits everyone and can assign any branch.</li>
 *   <li>MANAGER sees/edits only their own branch; new hires go to their branch;
 *       they cannot move an employee to another branch.</li>
 * </ul>
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EntityMapper mapper;
    private final CurrentUser currentUser;

    public EmployeeService(EmployeeRepository employeeRepository,
                           EntityMapper mapper,
                           CurrentUser currentUser) {
        this.employeeRepository = employeeRepository;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    /** List employees, scoped by role. */
    public List<EmployeeResponse> list() {
        List<Employee> employees = currentUser.isAdmin()
                ? employeeRepository.findAll()
                : employeeRepository.findByBranchId(currentUser.branchId());
        return employees.stream().map(mapper::toEmployeeResponse).toList();
    }

    /** Get one employee, enforcing branch ownership for non-admins. */
    public EmployeeResponse get(Integer empId) {
        Employee employee = findOrThrow(empId);
        assertCanAccess(employee);
        return mapper.toEmployeeResponse(employee);
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Employee employee = new Employee();
        applyEditableFields(employee, request);

        // Managers can only create employees in their own branch.
        if (currentUser.isAdmin()) {
            employee.setBranchId(request.getBranchId());
        } else {
            employee.setBranchId(currentUser.branchId());
        }

        return mapper.toEmployeeResponse(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Integer empId, EmployeeRequest request) {
        Employee employee = findOrThrow(empId);
        assertCanAccess(employee);

        applyEditableFields(employee, request);

        // Only admins may reassign an employee to a different branch.
        if (currentUser.isAdmin()) {
            employee.setBranchId(request.getBranchId());
        }
        // (Managers keep the existing branch — request.branchId is ignored.)

        return mapper.toEmployeeResponse(employeeRepository.save(employee));
    }

    @Transactional
    public void delete(Integer empId) {
        Employee employee = findOrThrow(empId);
        assertCanAccess(employee);
        employeeRepository.delete(employee);
    }

    // ---- helpers ------------------------------------------------------------

    private void applyEditableFields(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setBirthDay(request.getBirthDay());
        employee.setSex(request.getSex());
        employee.setSalary(request.getSalary());
        employee.setSuperId(request.getSuperId());
    }

    private Employee findOrThrow(Integer empId) {
        return employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee " + empId + " not found."));
    }

    /** The ownership check: a manager may only touch their own branch. */
    private void assertCanAccess(Employee employee) {
        if (currentUser.isAdmin()) {
            return;
        }
        Integer myBranch = currentUser.branchId();
        if (myBranch == null || !myBranch.equals(employee.getBranchId())) {
            throw new AccessDeniedOwnershipException(
                    "You can only access employees in your own branch.");
        }
    }
}
