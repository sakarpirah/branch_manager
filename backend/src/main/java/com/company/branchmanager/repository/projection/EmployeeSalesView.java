package com.company.branchmanager.repository.projection;

/**
 * A lightweight, read-only "projection" for sales grouped by employee.
 *
 * <p>Spring Data JPA can map query result columns straight onto the getters of
 * an interface like this — no entity or manual mapping needed. The alias names
 * in the JPQL (e.g. {@code AS employeeName}) must match the getter names.</p>
 */
public interface EmployeeSalesView {
    Integer getEmpId();
    String getEmployeeName();
    Long getTotalSales();
}
