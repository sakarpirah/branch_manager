package com.company.branchmanager.dto.auth;

/**
 * Response returned after a successful login. Contains the JWT the frontend
 * must send back on every future request (in the Authorization header), plus a
 * bit of profile info so the UI can greet the user and route by role.
 */
public record LoginResponse(
        String token,
        String tokenType,   // always "Bearer"
        Integer empId,
        String fullName,
        String role,
        Integer branchId
) {
}
