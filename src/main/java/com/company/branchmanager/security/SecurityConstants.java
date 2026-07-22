package com.company.branchmanager.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Central place for all JWT/security related constants and configured values.
 *
 * <p>The secret and expiration are injected from {@code application.yml}
 * (property {@code app.jwt.*}). Keeping them here means the rest of the code
 * reads clear names instead of magic strings.</p>
 */
@Component
public class SecurityConstants {

    /** HTTP header that carries the token. */
    public static final String HEADER = "Authorization";

    /** Every token value is prefixed with this word and a space. */
    public static final String TOKEN_PREFIX = "Bearer ";

    private final String jwtSecret;
    private final long jwtExpirationMs;

    public SecurityConstants(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration-ms}") long jwtExpirationMs) {
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String getJwtSecret() {
        return jwtSecret;
    }

    public long getJwtExpirationMs() {
        return jwtExpirationMs;
    }
}
