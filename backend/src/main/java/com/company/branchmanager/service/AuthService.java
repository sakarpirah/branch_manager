package com.company.branchmanager.service;

import com.company.branchmanager.dto.auth.LoginRequest;
import com.company.branchmanager.dto.auth.LoginResponse;
import com.company.branchmanager.dto.auth.RegisterRequest;
import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.entity.UserCredential;
import com.company.branchmanager.exception.BusinessRuleException;
import com.company.branchmanager.exception.ResourceNotFoundException;
import com.company.branchmanager.repository.EmployeeRepository;
import com.company.branchmanager.repository.UserCredentialRepository;
import com.company.branchmanager.security.CustomUserDetails;
import com.company.branchmanager.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles login and registration.
 *
 * <ul>
 *   <li><b>login</b>: verify id + password via Spring's AuthenticationManager,
 *       then hand back a signed JWT.</li>
 *   <li><b>register</b>: create a {@code user_credentials} row for an existing
 *       employee (admin-only in the controller).</li>
 * </ul>
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserCredentialRepository credentialRepository;
    private final EmployeeRepository employeeRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       PasswordEncoder passwordEncoder,
                       UserCredentialRepository credentialRepository,
                       EmployeeRepository employeeRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.credentialRepository = credentialRepository;
        this.employeeRepository = employeeRepository;
    }

    /**
     * Authenticate the user and return a token + basic profile.
     * A wrong id/password makes the AuthenticationManager throw
     * BadCredentialsException, which the GlobalExceptionHandler turns into 401.
     */
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        String.valueOf(request.getEmpId()), request.getPassword()));

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        String token = tokenProvider.generateToken(
                user.getEmpId(), user.getRole(), user.getBranchId());

        Employee employee = employeeRepository.findById(user.getEmpId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        String fullName = employee.getFirstName() + " " + employee.getLastName();

        return new LoginResponse(
                token, "Bearer", user.getEmpId(),
                fullName, user.getRole(), user.getBranchId());
    }

    /**
     * Create login credentials for an existing employee.
     */
    @Transactional
    public void register(RegisterRequest request) {
        // The employee must already exist (created via the employee endpoints).
        if (!employeeRepository.existsById(request.getEmpId())) {
            throw new ResourceNotFoundException(
                    "Cannot create a login: no employee with id " + request.getEmpId());
        }
        // One login per employee.
        if (credentialRepository.existsByEmpId(request.getEmpId())) {
            throw new BusinessRuleException(
                    "Employee " + request.getEmpId() + " already has a login.");
        }

        UserCredential credential = new UserCredential(
                request.getEmpId(),
                passwordEncoder.encode(request.getPassword()), // hash, never plain!
                request.getRole().name());

        credentialRepository.save(credential);
    }
}
