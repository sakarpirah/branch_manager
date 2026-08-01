package com.company.branchmanager.repository;

import com.company.branchmanager.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link Branch}.
 */
public interface BranchRepository extends JpaRepository<Branch, Integer> {

    /** Simple case-insensitive search by branch name. */
    List<Branch> findByBranchNameContainingIgnoreCase(String term);

    /** How many branches this employee currently manages (used when demoting). */
    long countByMgrId(Integer mgrId);
}
