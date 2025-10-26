package com.chatapp.authservice.AuthService.controller;

import com.chatapp.authservice.AuthService.entity.UserEntity;
import com.chatapp.authservice.AuthService.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles HTTP requests related to user authentication (registration, login, verification).
 * This layer focuses on mapping requests to service calls and mapping service results to HTTP responses.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // The Controller now only depends on the AuthService
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserEntity user) {
        try {
            // Delegate the core business logic to the service layer
            Map<String, Object> response = authService.registerUser(user);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Handle specific business exceptions (e.g., user exists)
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Handle unexpected server errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed due to a server error."));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserEntity loginRequest) {
        try {
            // Delegate the core business logic (validation, token generation) to the service layer
            Map<String, Object> response = authService.loginUser(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Handle authentication failures (user not found, invalid credentials)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Handle unexpected server errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Login failed due to a server error."));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                // This case should ideally be caught by the JwtAuthenticationEntryPoint,
                // but we include it for safety if the security context is empty.
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Not authenticated"));
            }

            String email = authentication.getName();

            // Delegate user info retrieval to the service layer
            Map<String, Object> userInfo = authService.getUserInfo(email);

            return ResponseEntity.ok(userInfo);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error getting user info: " + e.getMessage()));
        }
    }
}
