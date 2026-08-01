package com.company.branchmanager.dto.client;

/**
 * Outgoing view of a client, enriched with branch name and its revenue.
 */
public record ClientResponse(
        Integer clientId,
        String clientName,
        Integer branchId,
        String branchName,
        long totalRevenue
) {
}
