package com.company.branchmanager.repository;

import com.company.branchmanager.entity.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access for {@link UserCredential}. Used during login to look up the
 * stored password hash and role for an employee.
 */
public interface UserCredentialRepository
        extends JpaRepository<UserCredential, Integer> {

    boolean existsByEmpId(Integer empId);
}
