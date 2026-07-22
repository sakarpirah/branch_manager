package com.company.branchmanager.controller;

import com.company.branchmanager.dto.sales.SaleRequest;
import com.company.branchmanager.dto.sales.SaleResponse;
import com.company.branchmanager.service.SalesService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Sales endpoints. Any authenticated role may use these; the service decides
 * what each role can see or do (employees only for themselves, etc.).
 */
@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    /** Sales history / table, scoped by role. */
    @GetMapping
    public List<SaleResponse> list() {
        return salesService.list();
    }

    /** Log a sale (adds to the running total for an employee/client pair). */
    @PostMapping
    public ResponseEntity<SaleResponse> logSale(@Valid @RequestBody SaleRequest request) {
        return ResponseEntity.ok(salesService.logSale(request));
    }
}
