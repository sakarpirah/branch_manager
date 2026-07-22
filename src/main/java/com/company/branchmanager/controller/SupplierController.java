package com.company.branchmanager.controller;

import com.company.branchmanager.dto.supplier.SupplierRequest;
import com.company.branchmanager.dto.supplier.SupplierResponse;
import com.company.branchmanager.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Supplier endpoints — ADMIN and MANAGER only (managers scoped to their branch).
 */
@RestController
@RequestMapping("/api/suppliers")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public List<SupplierResponse> list() {
        return supplierService.list();
    }

    @PostMapping
    public ResponseEntity<SupplierResponse> create(
            @Valid @RequestBody SupplierRequest request) {
        return ResponseEntity.ok(supplierService.create(request));
    }

    /**
     * Delete a supplier identified by its composite key (branch + name).
     * Example: DELETE /api/suppliers/2/Hammer%20Mill
     */
    @DeleteMapping("/{branchId}/{supplierName}")
    public ResponseEntity<Void> delete(@PathVariable Integer branchId,
                                       @PathVariable String supplierName) {
        supplierService.delete(branchId, supplierName);
        return ResponseEntity.noContent().build();
    }
}
