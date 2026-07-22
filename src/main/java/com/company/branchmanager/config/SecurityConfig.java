package com.company.branchmanager.config;

import com.company.branchmanager.security.JwtAuthenticationEntryPoint;
import com.company.branchmanager.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * The heart of our security setup.
 *
 * <ul>
 *   <li>Stateless (no HTTP session) — every request must carry a JWT.</li>
 *   <li>CSRF disabled — safe because we don't use cookies for auth.</li>
 *   <li>CORS enabled for the React frontend.</li>
 *   <li>Coarse route rules here; fine-grained rules via {@code @PreAuthorize}
 *       on controllers (enabled by {@code @EnableMethodSecurity}).</li>
 * </ul>
 */
@Configuration
@EnableMethodSecurity  // turns on @PreAuthorize / @PostAuthorize annotations
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    // Allowed frontend origins are injected from application.yml.
    private final String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint authenticationEntryPoint,
                          @org.springframework.beans.factory.annotation.Value(
                                  "${app.cors.allowed-origins}") String allowedOrigins) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Enable CORS using the bean below.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // No cookies/sessions -> CSRF protection is unnecessary.
                .csrf(AbstractHttpConfigurer::disable)
                // Return JSON 401 instead of a redirect/HTML page.
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint(authenticationEntryPoint))
                // Fully stateless.
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Route-level access rules.
                .authorizeHttpRequests(auth -> auth
                        // Public: login/register + H2 console + preflight.
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Everything else requires a valid token.
                        .anyRequest().authenticated());

        // Allow the H2 console to render inside a frame (dev convenience).
        http.headers(headers ->
                headers.frameOptions(frame -> frame.sameOrigin()));

        // Run our JWT filter before Spring's username/password filter.
        http.addFilterBefore(jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt is the industry-standard, salted password hashing algorithm.
     * We never store or compare plain-text passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes the AuthenticationManager so the AuthController can use it to
     * verify a login (employee id + password).
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * CORS rules so the React app (a different origin) can call this API.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        config.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
