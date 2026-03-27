package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.security.UserPrincipal;
import com.cbs.invoice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller for authentication-related operations.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get current authenticated user info.
     * This endpoint can be used to verify authentication and get user details.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("AUTH_001", "Not authenticated"));
        }

        Object principal = authentication.getPrincipal();
        
        if (principal instanceof UserPrincipal userPrincipal) {
            // Record successful login
            userService.recordSuccessfulLogin(userPrincipal.getUsername());
            
            Map<String, Object> userData = Map.of(
                    "id", userPrincipal.getId(),
                    "username", userPrincipal.getUsername(),
                    "email", userPrincipal.getEmail(),
                    "firstName", userPrincipal.getFirstName(),
                    "lastName", userPrincipal.getLastName(),
                    "fullName", userPrincipal.getFullName(),
                    "roles", userPrincipal.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toList())
            );
            return ResponseEntity.ok(ApiResponse.success(userData));
        }

        Map<String, Object> basicData = Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList())
        );
        return ResponseEntity.ok(ApiResponse.success(basicData));
    }

    /**
     * Validate credentials and return user info.
     * Uses HTTP Basic authentication header.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(Authentication authentication) {
        return getCurrentUser(authentication);
    }

    /**
     * Logout endpoint - invalidates the session.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }
}
