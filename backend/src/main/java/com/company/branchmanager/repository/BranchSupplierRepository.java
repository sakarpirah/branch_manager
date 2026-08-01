package com.company.branchmanager.repository;

import com.company.branchmanager.entity.BranchSupplier;
import com.company.branchmanager.entity.BranchSupplierId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data-access for {@link BranchSupplier} (composite key).
 */
public interface BranchSupplierRepository
        extends JpaRepository<BranchSupplier, BranchSupplierId> {

    /** All suppliers for a branch (used by admin and branch-scoped managers). */
    List<BranchSupplier> findByIdBranchId(Integer branchId);
}
