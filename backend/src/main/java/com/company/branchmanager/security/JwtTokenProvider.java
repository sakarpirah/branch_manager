package com.company.branchmanager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Creates and validates JSON Web Tokens (JWTs).
 *
 * <p>A JWT is a signed, self-contained string. We put the employee id (subject)
 * plus role and branch id inside it. Because it is signed with our secret, no
 * one can tamper with it. On each request the {@link JwtAuthenticationFilter}
 * uses this class to verify the token and read those claims.</p>
 */
@Component
public class JwtTokenProvider {

    private final SecurityConstants constants;
    private final SecretKey signingKey;

    public JwtTokenProvider(SecurityConstants constants) {
        this.constants = constants;
        // Build an HMAC-SHA signing key from the configured secret string.
        this.signingKey = Keys.hmacShaKeyFor(
                constants.getJwtSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Build a signed token for a freshly-authenticated user.
     */
    public String generateToken(Integer empId, String role, Integer branchId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + constants.getJwtExpirationMs());

        return Jwts.builder()
                .subject(String.valueOf(empId))   // "sub" = who the token is for
                .claim("role", role)
                .claim("branchId", branchId)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    /** Read the employee id (the subject) out of a valid token. */
    public Integer getEmpId(String token) {
        return Integer.valueOf(parse(token).getSubject());
    }

    /** Read the role claim out of a valid token. */
    public String getRole(String token) {
        return parse(token).get("role", String.class);
    }

    /**
     * @return true if the token's signature is valid and it has not expired.
     */
    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            // Invalid signature, malformed, or expired token.
            return false;
        }
    }

    /** Verify signature + expiry and return the claims. Throws if invalid. */
    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
