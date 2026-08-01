package com.company.branchmanager.dto.sales;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Incoming body to log/record a sale (create or add to an employee/client
 * pair's running total).
 */
public class SaleRequest {

    /**
     * The selling employee. For an employee logging their own sale this is
     * ignored and forced to the logged-in user. Managers may set it to anyone
     * on their team.
     */
    private Integer empId;

    @NotNull(message = "clientId is required")
    private Integer clientId;

    @NotNull(message = "amount is required")
    @Positive(message = "amount must be greater than zero")
    private Integer amount;

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }
}
