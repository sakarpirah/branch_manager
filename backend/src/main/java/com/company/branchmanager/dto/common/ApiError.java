package com.company.branchmanager.dto.common;

import java.time.Instant;

/**
 * Standard shape for every error our API returns, so the React frontend can
 * rely on a consistent JSON structure. Built by the GlobalExceptionHandler.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
