package com.company.branchmanager.repository.projection;

/**
 * Read-only projection for sales grouped by client.
 */
public interface ClientSalesView {
    Integer getClientId();
    String getClientName();
    Long getTotalSales();
}
