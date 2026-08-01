package com.company.branchmanager.repository;

import com.company.branchmanager.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Data-access for {@link Client}.
 */
public interface ClientRepository extends JpaRepository<Client, Integer> {

    /** All clients owned by a branch (manager's "My Clients"). */
    List<Client> findByBranchId(Integer branchId);

    long countByBranchId(Integer branchId);

    /**
     * Clients that a specific employee personally works with (employee's
     * "My Clients"). Joins client -> works_with on client id.
     */
    @Query("SELECT c FROM Client c "
            + "WHERE c.clientId IN "
            + "(SELECT w.id.clientId FROM WorksWith w WHERE w.id.empId = :empId)")
    List<Client> findClientsForEmployee(@Param("empId") Integer empId);
}
