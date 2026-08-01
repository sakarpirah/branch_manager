package com.company.branchmanager.exception;

/**
 * Thrown when an authenticated user tries to access data they don't own — for
 * example a manager reaching into another branch. Mapped to HTTP 403 (Forbidden)
 * by the {@code GlobalExceptionHandler}. This is the "ownership check" the
 * project brief describes (beyond a plain role check).
 */
public class AccessDeniedOwnershipException extends RuntimeException {
    public AccessDeniedOwnershipException(String message) {
        super(message);
    }
}
