package com.company.branchmanager.repository;

import com.company.branchmanager.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Data-access for {@link Employee}. Extending {@link JpaRepository} gives us
 * findAll/findById/save/delete "for free". We add a couple of derived and
 * custom queries for role-scoped views.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    /** All employees at a given branch (used by managers to see "My Team"). */
    List<Employee> findByBranchId(Integer branchId);

    /** Count employees at a branch (used in the manager dashboard). */
    long countByBranchId(Integer branchId);

    /**
     * Case-insensitive search by first or last name — used by the admin
     * employee list search box.
     */
    @Query("SELECT e FROM Employee e "
            + "WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :term, '%')) "
            + "   OR LOWER(e.lastName)  LIKE LOWER(CONCAT('%', :term, '%'))")
    List<Employee> searchByName(@Param("term") String term);
}
