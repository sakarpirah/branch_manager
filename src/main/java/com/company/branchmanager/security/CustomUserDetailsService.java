package com.company.branchmanager.security;

import com.company.branchmanager.entity.Employee;
import com.company.branchmanager.entity.UserCredential;
import com.company.branchmanager.repository.EmployeeRepository;
import com.company.branchmanager.repository.UserCredentialRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

/**
 * Loads a user from the database so Spring Security can authenticate them.
 *
 * <p>The "username" is the employee id. We fetch the credentials row and the
 * matching employee row and wrap them in {@link CustomUserDetails}.</p>
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserCredentialRepository credentialRepository;
    private final EmployeeRepository employeeRepository;

    public CustomUserDetailsService(UserCredentialRepository credentialRepository,
                                    EmployeeRepository employeeRepository) {
        this.credentialRepository = credentialRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        final Integer empId;
        try {
            empId = Integer.valueOf(username);
        } catch (NumberFormatException ex) {
            throw new UsernameNotFoundException("Invalid employee id: " + username);
        }

        UserCredential credential = credentialRepository.findById(empId)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No login found for employee id " + empId));

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No employee found for id " + empId));

        return new CustomUserDetails(credential, employee);
    }
}
