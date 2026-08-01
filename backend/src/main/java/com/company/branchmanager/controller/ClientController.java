package com.company.branchmanager.controller;

import com.company.branchmanager.dto.client.ClientRequest;
import com.company.branchmanager.dto.client.ClientResponse;
import com.company.branchmanager.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Client endpoints. All three roles may READ (the service scopes what they see:
 * admin=all, manager=branch, employee=own clients). Only ADMIN/MANAGER may
 * create/update/delete.
 */
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<ClientResponse> list() {
        return clientService.list();
    }

    @GetMapping("/{id}")
    public ClientResponse get(@PathVariable Integer id) {
        return clientService.get(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    public ResponseEntity<ClientResponse> create(
            @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.create(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Integer id,
                                 @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
