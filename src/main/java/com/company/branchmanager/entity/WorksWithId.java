package com.company.branchmanager.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key for {@link WorksWith} (emp_id + client_id).
 *
 * <p>JPA requires a separate {@code @Embeddable} class when a table has a
 * primary key made of more than one column. It must implement
 * {@link Serializable} and override {@code equals}/{@code hashCode}.</p>
 */
@Embeddable
public class WorksWithId implements Serializable {

    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "client_id")
    private Integer clientId;

    public WorksWithId() {
    }

    public WorksWithId(Integer empId, Integer clientId) {
        this.empId = empId;
        this.clientId = clientId;
    }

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorksWithId)) return false;
        WorksWithId that = (WorksWithId) o;
        return Objects.equals(empId, that.empId)
                && Objects.equals(clientId, that.clientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(empId, clientId);
    }
}
