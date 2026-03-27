package com.cbs.invoice.config;

import com.cbs.invoice.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the application.
 * Configures authentication, authorization, and password encoding.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /**
     * Main security filter chain for all endpoints.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for REST API and H2 console
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                        .ignoringRequestMatchers("/api/**")
                )
                
                // Authorization rules
                .authorizeHttpRequests(auth -> auth
                        // H2 Console - restricted to ADMIN only
                        .requestMatchers("/h2-console/**").hasRole("ADMIN")
                        
                        // Public endpoints
                        .requestMatchers("/api/invoices/system/health/**").permitAll()
                        
                        // Admin-only endpoints
                        .requestMatchers("/api/invoices/admin/**").hasRole("ADMIN")
                        
                        // All other API endpoints require authentication
                        .requestMatchers("/api/**").authenticated()
                        
                        // Any other request requires authentication
                        .anyRequest().authenticated()
                )
                
                // Enable HTTP Basic authentication for REST API
                .httpBasic(basic -> {})
                
                // Form login for H2 console (Spring Security default login page)
                .formLogin(form -> form
                        .defaultSuccessUrl("/h2-console/", true)
                        .permitAll()
                )
                
                // Logout
                .logout(logout -> logout.permitAll())
                
                // Allow H2 console frames
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                );

        return http.build();
    }

    /**
     * Password encoder using BCrypt.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication manager for programmatic authentication.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
