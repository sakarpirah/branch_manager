package com.company.branchmanager.entity;

/**
 * The three roles in the system. Kept as a simple enum so the code is
 * self-documenting and typo-proof.
 *
 * <p>Spring Security expects authorities prefixed with {@code ROLE_}. We store
 * the plain name ("ADMIN") in the database and add the prefix when building the
 * Spring Security authority — see {@code CustomUserDetails}.</p>
 */
public enum Role {
    ADMIN,
    MANAGER,
    EMPLOYEE
}
