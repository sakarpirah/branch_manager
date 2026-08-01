package com.company.branchmanager.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Maps to the {@code employee} table.
 *
 * <p>An employee belongs to a branch, may have a supervisor (another employee),
 * and may be the manager of a branch. We keep the relationships simple and
 * readable for learning purposes.</p>
 */
@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // uses AUTO_INCREMENT
    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "birth_day")
    private LocalDate birthDay;

    /** "M" or "F" as a single character (matches the base schema VARCHAR(1)). */
    @Column(name = "sex")
    private String sex;

    @Column(name = "salary")
    private Integer salary;

    /** Self-reference: this employee's supervisor. May be null. */
    @Column(name = "super_id")
    private Integer superId;

    /** The branch this employee works at. May be null (matches base schema). */
    @Column(name = "branch_id")
    private Integer branchId;

    public Employee() {
    }

    // ---- Getters & setters --------------------------------------------------

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthDay() {
        return birthDay;
    }

    public void setBirthDay(LocalDate birthDay) {
        this.birthDay = birthDay;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public Integer getSalary() {
        return salary;
    }

    public void setSalary(Integer salary) {
        this.salary = salary;
    }

    public Integer getSuperId() {
        return superId;
    }

    public void setSuperId(Integer superId) {
        this.superId = superId;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public void setBranchId(Integer branchId) {
        this.branchId = branchId;
    }
}
