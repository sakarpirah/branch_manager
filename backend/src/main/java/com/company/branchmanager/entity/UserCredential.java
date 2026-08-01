package com.company.branchmanager.entity;

import jakarta.persistence.*;

/**
 * Maps to the new {@code user_credentials} table (added for authentication).
 *
 * <p>This table stores the login secret (a BCrypt hash — never the plain
 * password!) and the role for each employee. The primary key {@code emp_id}
 * is ALSO a foreign key to {@link Employee}, giving a strict one-to-one link.</p>
 */
@Entity
@Table(name = "user_credentials")
public class UserCredential {

    /**
     * Same value as the linked employee's id. We assign it ourselves (it is not
     * generated) because it must match an existing employee.
     */
    @Id
    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /** "ADMIN", "MANAGER" or "EMPLOYEE" (see {@link Role}). */
    @Column(name = "role", nullable = false, length = 20)
    private String role;

    @Column(name = "is_active")
    private Boolean isActive = true;

    public UserCredential() {
    }

    public UserCredential(Integer empId, String passwordHash, String role) {
        this.empId = empId;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = true;
    }

    // ---- Getters & setters --------------------------------------------------

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
