package com.company.branchmanager.controller;

import com.company.branchmanager.dto.auth.LoginRequest;
import com.company.branchmanager.dto.auth.LoginResponse;
import com.company.branchmanager.dto.auth.RegisterRequest;
import com.company.branchmanager.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Public authentication endpoints.
 *
 * <ul>
 *   <li>{@code POST /api/auth/login} — anyone may attempt to log in.</li>
 *   <li>{@code POST /api/auth/register} — ADMIN only (creates a login for an
 *       existing employee).</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Only admins may create logins. Note: /api/auth/** is permitted at the
     * route level, so this method-level @PreAuthorize is what enforces the rule.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("Login created for employee " + request.getEmpId());
    }
}
