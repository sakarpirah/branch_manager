package com.company.branchmanager.dto.employee;

import java.time.LocalDate;

/**
 * Outgoing view of an employee. We add friendly extras (branch name, supervisor
 * name) that the frontend tables want, without exposing the raw entity.
 */
public record EmployeeResponse(
        Integer empId,
        String firstName,
        String lastName,
        LocalDate birthDay,
        String sex,
        Integer salary,
        Integer superId,
        String supervisorName,
        Integer branchId,
        String branchName
) {
}
