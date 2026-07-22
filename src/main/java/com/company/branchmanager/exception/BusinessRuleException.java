package com.company.branchmanager.exception;

/**
 * Thrown for invalid business operations, e.g. registering a login for an
 * employee who already has one. Mapped to HTTP 400/409.
 */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
