package com.company.branchmanager.entity;

import jakarta.persistence.*;

/**
 * Maps to the {@code works_with} table — the sales relationship between an
 * employee and a client. {@code total_sales} is the running dollar total for
 * that employee/client pair.
 *
 * <p>The primary key is a composite of emp_id + client_id, represented by
 * {@link WorksWithId} and marked with {@code @EmbeddedId}.</p>
 */
@Entity
@Table(name = "works_with")
public class WorksWith {

    @EmbeddedId
    private WorksWithId id;

    @Column(name = "total_sales")
    private Integer totalSales;

    public WorksWith() {
    }

    public WorksWith(WorksWithId id, Integer totalSales) {
        this.id = id;
        this.totalSales = totalSales;
    }

    public WorksWithId getId() {
        return id;
    }

    public void setId(WorksWithId id) {
        this.id = id;
    }

    public Integer getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(Integer totalSales) {
        this.totalSales = totalSales;
    }
}
