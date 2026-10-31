
package com.avilist.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Defines the security settings for incoming HTTP requests.

    /* Configures which API endpoints require authentication.
    Permitted endpoints:
    /api/birds/** - Allows unauthenticated access to all bird endpoints.
    /error - Allows Spring to handle and return error responses.
    Restricted endpoints:
    Any other endpoint requires authentication.
    Authentication:
    HTTP Basic - Uses a username and password to authenticate requests.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        // Disable CSRF protection because this backend currently uses a REST API.
        http
            .csrf(csrf -> csrf.disable())

            // Allow public access to bird endpoints and Spring error handling.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/birds/**", "/error","/api/health/db").permitAll()

                // Require authentication for all other endpoints.
                .anyRequest().authenticated()
            )

            // Enable HTTP Basic authentication for protected endpoints.
            .httpBasic(Customizer.withDefaults());

        // Build and return the configured security filter chain.
        return http.build();
    }
}
