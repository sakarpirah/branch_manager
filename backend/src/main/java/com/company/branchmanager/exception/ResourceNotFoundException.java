package com.company.branchmanager.exception;

/**
 * Thrown when a requested entity (employee, branch, client...) does not exist.
 * Mapped to HTTP 404 by the {@code GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
