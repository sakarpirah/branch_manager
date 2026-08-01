package com.company.branchmanager.security;

import com.company.branchmanager.exception.AccessDeniedOwnershipException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Small helper to read the currently logged-in user out of Spring Security's
 * context. Services use this to know "who is asking" so they can scope data.
 */
@Component
public class CurrentUser {

    /** @return the CustomUserDetails for the logged-in caller. */
    public CustomUserDetails get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new AccessDeniedOwnershipException("No authenticated user found.");
        }
        return details;
    }

    public Integer empId() {
        return get().getEmpId();
    }

    public Integer branchId() {
        return get().getBranchId();
    }

    public String role() {
        return get().getRole();
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role());
    }

    public boolean isManager() {
        return "MANAGER".equals(role());
    }
}
