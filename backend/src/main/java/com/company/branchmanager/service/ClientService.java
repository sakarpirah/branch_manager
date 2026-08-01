package com.company.branchmanager.service;

import com.company.branchmanager.dto.client.ClientRequest;
import com.company.branchmanager.dto.client.ClientResponse;
import com.company.branchmanager.entity.Client;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.entity.WorksWith;
import com.company.branchmanager.entity.WorksWithId;
import com.company.branchmanager.exception.AccessDeniedOwnershipException;
import com.company.branchmanager.exception.BusinessRuleException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.ClientRepository;
import com.company.branchmanager.repository.EmployeeRepository;
import com.company.branchmanager.repository.WorksWithRepository;
import com.company.branchmanager.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for clients with role scoping:
 * <ul>
 *   <li>ADMIN: read-only access to all clients.</li>
 *   <li>MANAGER: create/update/delete clients in their branch and assign
 *       employees via works_with.</li>
 *   <li>EMPLOYEE: only the clients they personally work with.</li>
 * </ul>
 */
@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final WorksWithRepository worksWithRepository;
    private final EntityMapper mapper;
    private final CurrentUser currentUser;

    public ClientService(ClientRepository clientRepository,
                         EmployeeRepository employeeRepository,
                         WorksWithRepository worksWithRepository,
                         EntityMapper mapper,
                         CurrentUser currentUser) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.worksWithRepository = worksWithRepository;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    public List<ClientResponse> list() {
        List<Client> clients;
        if (currentUser.isAdmin()) {
            clients = clientRepository.findAll();
        } else if (currentUser.isManager()) {
            clients = clientRepository.findByBranchId(currentUser.branchId());
        } else {
            clients = clientRepository.findClientsForEmployee(currentUser.empId());
        }
        return clients.stream().map(this::toResponse).toList();
    }

    public ClientResponse get(Integer clientId) {
        Client client = findOrThrow(clientId);
        assertCanAccess(client);
        return toResponse(client);
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        if (request.getEmployeeEmpId() == null) {
            throw new BusinessRuleException(
                    "An employee must be assigned when creating a client.");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeEmpId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee " + request.getEmployeeEmpId() + " not found."));

        Integer branchId = currentUser.branchId();
        if (!branchId.equals(employee.getBranchId())) {
            throw new BusinessRuleException(
                    "The assigned employee must belong to your branch.");
        }

        Client client = new Client();
        client.setClientName(request.getClientName());
        client.setBranchId(branchId);
        client = clientRepository.save(client);

        WorksWithId linkId = new WorksWithId(employee.getEmpId(), client.getClientId());
        WorksWith link = new WorksWith(linkId, 0);
        worksWithRepository.save(link);

        return toResponse(client);
    }

    @Transactional
    public ClientResponse update(Integer clientId, ClientRequest request) {
        Client client = findOrThrow(clientId);
        assertCanAccess(client);
        client.setClientName(request.getClientName());
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public void delete(Integer clientId) {
        Client client = findOrThrow(clientId);
        assertCanAccess(client);
        clientRepository.delete(client);
    }

    // ---- helpers ------------------------------------------------------------

    private Client findOrThrow(Integer clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client " + clientId + " not found."));
    }

    private void assertCanAccess(Client client) {
        if (currentUser.isAdmin()) {
            return;
        }
        if (currentUser.isManager()) {
            if (!currentUser.branchId().equals(client.getBranchId())) {
                throw new AccessDeniedOwnershipException(
                        "You can only access clients in your own branch.");
            }
            return;
        }
        // Employee: must personally work with this client.
        boolean linked = worksWithRepository.findByIdClientId(client.getClientId())
                .stream()
                .anyMatch(w -> w.getId().getEmpId().equals(currentUser.empId()));
        if (!linked) {
            throw new AccessDeniedOwnershipException(
                    "You can only access clients you personally work with.");
        }
    }

    private ClientResponse toResponse(Client client) {
        long revenue = worksWithRepository.findByIdClientId(client.getClientId())
                .stream().mapToLong(WorksWith::getTotalSales).sum();
        return new ClientResponse(
                client.getClientId(), client.getClientName(),
                client.getBranchId(), mapper.branchName(client.getBranchId()),
                revenue);
    }
}
