package com.company.branchmanager.security;

import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.entity.UserCredential;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Adapts our own {@link UserCredential} + {@link Employee} data to the
 * {@link UserDetails} contract that Spring Security understands.
 *
 * <p>We also expose {@code empId} and {@code branchId} here, because the
 * service layer needs the current user's branch to enforce data isolation.</p>
 */
public class CustomUserDetails implements UserDetails {

    private final Integer empId;
    private final Integer branchId;
    private final String role;          // e.g. "ADMIN"
    private final String passwordHash;
    private final boolean active;

    public CustomUserDetails(UserCredential credential, Employee employee) {
        this.empId = credential.getEmpId();
        this.branchId = employee.getBranchId();
        this.role = credential.getRole();
        this.passwordHash = credential.getPasswordHash();
        this.active = Boolean.TRUE.equals(credential.getIsActive());
    }

    public Integer getEmpId() {
        return empId;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public String getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring Security's hasRole("ADMIN") looks for authority "ROLE_ADMIN".
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        // We use the employee id (as a string) as the unique username.
        return String.valueOf(empId);
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
