package com.company.branchmanager.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Maps to the {@code branch} table.
 *
 * <p>A branch has an optional manager ({@code mgr_id}) who is an employee, and
 * the date that manager started.</p>
 */
@Entity
@Table(name = "branch")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Integer branchId;

    @Column(name = "branch_name")
    private String branchName;

    /** The employee id of the branch manager. May be null (no manager yet). */
    @Column(name = "mgr_id")
    private Integer mgrId;

    @Column(name = "mgr_start_date")
    private LocalDate mgrStartDate;

    public Branch() {
    }

    // ---- Getters & setters --------------------------------------------------

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public Integer getMgrId() {
        return mgrId;
    }

    public void setMgrId(Integer mgrId) {
        this.mgrId = mgrId;
    }

    public LocalDate getMgrStartDate() {
        return mgrStartDate;
    }

    public void setMgrStartDate(LocalDate mgrStartDate) {
        this.mgrStartDate = mgrStartDate;
    }
}
