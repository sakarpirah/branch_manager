package com.company.branchmanager.config;

import com.company.branchmanager.entity.Branch;
import com.company.branchmanager.entity.UserCredential;
import com.company.branchmanager.repository.BranchRepository;
import com.company.branchmanager.repository.EmployeeRepository;
import com.company.branchmanager.repository.UserCredentialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds LOGIN credentials for the demo employees after the business data has
 * been loaded by {@code data.sql}.
 *
 * <p>We do this in Java (not SQL) so passwords are correctly BCrypt-hashed by
 * the same {@link PasswordEncoder} the app uses to verify them. Every seeded
 * employee gets the password {@code password123}. Roles:
 * <ul>
 *   <li>emp 100 (David Wallace)  -> ADMIN</li>
 *   <li>emp 102 (Michael Scott)  -> MANAGER (Scranton)</li>
 *   <li>emp 106 (Josh Porter)    -> MANAGER (Stamford)</li>
 *   <li>everyone else            -> EMPLOYEE</li>
 * </ul>
 * This runner is idempotent: it only creates credentials that don't exist yet.
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String DEFAULT_PASSWORD = "password123";

    @Bean
    CommandLineRunner seedCredentials(EmployeeRepository employeeRepository,
                                      BranchRepository branchRepository,
                                      UserCredentialRepository credentialRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            if (employeeRepository.count() == 0) {
                log.info("No employees found — skipping credential seeding.");
                return;
            }

            employeeRepository.findAll().forEach(employee -> {
                Integer empId = employee.getEmpId();
                if (credentialRepository.existsById(empId)) {
                    return; // already has a login
                }

                String role = decideRole(empId, branchRepository);
                UserCredential credential = new UserCredential(
                        empId, passwordEncoder.encode(DEFAULT_PASSWORD), role);
                credentialRepository.save(credential);
            });

            log.info("=== Demo logins ready (password for all: '{}') ===", DEFAULT_PASSWORD);
            log.info("  ADMIN    -> empId 100 (David Wallace)");
            log.info("  MANAGER  -> empId 102 (Michael Scott, Scranton)");
            log.info("  MANAGER  -> empId 106 (Josh Porter, Stamford)");
            log.info("  EMPLOYEE -> empId 105 (Stanley Hudson), 108 (Jim Halpert), ...");
        };
    }

    /**
     * A person is a MANAGER if they are listed as the mgr_id of any branch;
     * emp 100 is our ADMIN; everyone else is an EMPLOYEE.
     */
    private String decideRole(Integer empId, BranchRepository branchRepository) {
        if (empId.equals(100)) {
            return "ADMIN";
        }
        boolean isManager = branchRepository.findAll().stream()
                .map(Branch::getMgrId)
                .anyMatch(mgrId -> empId.equals(mgrId));
        return isManager ? "MANAGER" : "EMPLOYEE";
    }
}
