package com.company.branchmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point. Running the {@code main} method boots the whole
 * Spring context (web server, security, JPA, etc.).
 */
@SpringBootApplication
public class BranchManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BranchManagerApplication.class, args);
    }
}
