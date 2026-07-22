package com.company.branchmanager.service;

import com.company.branchmanager.dto.supplier.SupplierRequest;
import com.company.branchmanager.dto.supplier.SupplierResponse;
import com.company.branchmanager.entity.BranchSupplier;
import com.company.branchmanager.entity.BranchSupplierId;
import com.company.branchmanager.exception.AccessDeniedOwnershipException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.BranchSupplierRepository;
import com.company.branchmanager.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for branch suppliers. ADMIN can manage any branch; MANAGER is
 * locked to their own branch.
 */
@Service
public class SupplierService {

    private final BranchSupplierRepository supplierRepository;
    private final EntityMapper mapper;
    private final CurrentUser currentUser;

    public SupplierService(BranchSupplierRepository supplierRepository,
                           EntityMapper mapper,
                           CurrentUser currentUser) {
        this.supplierRepository = supplierRepository;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    public List<SupplierResponse> list() {
        List<BranchSupplier> suppliers = currentUser.isAdmin()
                ? supplierRepository.findAll()
                : supplierRepository.findByIdBranchId(currentUser.branchId());
        return suppliers.stream().map(this::toResponse).toList();
    }

    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        Integer branchId = currentUser.isAdmin()
                ? request.getBranchId()
                : currentUser.branchId();

        BranchSupplierId id = new BranchSupplierId(branchId, request.getSupplierName());
        BranchSupplier supplier = new BranchSupplier(id, request.getSupplyType());
        return toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public void delete(Integer branchId, String supplierName) {
        // Managers may only delete within their own branch.
        if (!currentUser.isAdmin() && !currentUser.branchId().equals(branchId)) {
            throw new AccessDeniedOwnershipException(
                    "You can only manage suppliers for your own branch.");
        }
        BranchSupplierId id = new BranchSupplierId(branchId, supplierName);
        BranchSupplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supplier '" + supplierName + "' not found for branch " + branchId));
        supplierRepository.delete(supplier);
    }

    private SupplierResponse toResponse(BranchSupplier supplier) {
        Integer branchId = supplier.getId().getBranchId();
        return new SupplierResponse(
                branchId, mapper.branchName(branchId),
                supplier.getId().getSupplierName(), supplier.getSupplyType());
    }
}
