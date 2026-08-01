package com.company.branchmanager.service;

import com.company.branchmanager.dto.employee.EmployeeResponse;
import com.company.branchmanager.entity.Branch;
import com.company.branchmanager.entity.Client;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.repository.BranchRepository;
import com.company.branchmanager.repository.EmployeeRepository;
import org.springframework.stereotype.Component;

/**
 * Converts entities into response DTOs, filling in friendly extras like branch
 * names and supervisor names. Keeping this logic in one place avoids repeating
 * the same lookups across services.
 */
@Component
public class EntityMapper {

    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;

    public EntityMapper(BranchRepository branchRepository,
                        EmployeeRepository employeeRepository) {
        this.branchRepository = branchRepository;
        this.employeeRepository = employeeRepository;
    }

    /** Look up a branch name, or return "-" if the id is null/unknown. */
    public String branchName(Integer branchId) {
        if (branchId == null) {
            return "-";
        }
        return branchRepository.findById(branchId)
                .map(Branch::getBranchName)
                .orElse("-");
    }

    /** Look up a person's full name, or return "-" if unknown. */
    public String employeeName(Integer empId) {
        if (empId == null) {
            return "-";
        }
        return employeeRepository.findById(empId)
                .map(e -> e.getFirstName() + " " + e.getLastName())
                .orElse("-");
    }

    public EmployeeResponse toEmployeeResponse(Employee e) {
        return new EmployeeResponse(
                e.getEmpId(), e.getFirstName(), e.getLastName(), e.getBirthDay(),
                e.getSex(), e.getSalary(), e.getSuperId(),
                employeeName(e.getSuperId()),
                e.getBranchId(), branchName(e.getBranchId()));
    }
}
