package com.company.branchmanager.controller;

import com.company.branchmanager.dto.branch.AssignManagerRequest;
import com.company.branchmanager.dto.branch.BranchRequest;
import com.company.branchmanager.dto.branch.BranchResponse;
import com.company.branchmanager.service.BranchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Branch endpoints — ADMIN only (branch structure is company-wide).
 */
@RestController
@RequestMapping("/api/branches")
@PreAuthorize("hasRole('ADMIN')")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    public List<BranchResponse> list() {
        return branchService.list();
    }

    @GetMapping("/{id}")
    public BranchResponse get(@PathVariable Integer id) {
        return branchService.get(id);
    }

    @PostMapping
    public ResponseEntity<BranchResponse> create(
            @Valid @RequestBody BranchRequest request) {
        return ResponseEntity.ok(branchService.create(request));
    }

    @PutMapping("/{id}")
    public BranchResponse update(@PathVariable Integer id,
                                 @Valid @RequestBody BranchRequest request) {
        return branchService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        branchService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** Assign an employee as this branch's manager. */
    @PostMapping("/{id}/assign-manager")
    public BranchResponse assignManager(@PathVariable Integer id,
                                        @Valid @RequestBody AssignManagerRequest request) {
        return branchService.assignManager(id, request);
    }
}
