package com.chatapp.authservice.AuthService.service;

import com.chatapp.authservice.AuthService.entity.UserEntity;
import com.chatapp.authservice.AuthService.repository.UserRepository;
import com.chatapp.authservice.AuthService.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Handles user registration business logic.
     * @param user The user object containing email and raw password.
     * @return A map containing confirmation data.
     * @throws RuntimeException if the user already exists.
     */
    public Map<String, Object> registerUser(UserEntity user) {
        // 1. Check if user already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists");
        }

        // 2. Encode password and save user
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserEntity savedUser = userRepository.save(user);

        // 3. Prepare response data
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully!");
        response.put("userId", savedUser.getId());
        return response;
    }

    /**
     * Handles user login business logic and token generation.
     * @param email The user's email.
     * @param rawPassword The user's raw password.
     * @return A map containing the generated JWT token and user details.
     * @throws RuntimeException if user is not found or credentials are invalid.
     */
    public Map<String, Object> loginUser(String email, String rawPassword) {
        // 1. Find user by email
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Validate password
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // 3. Generate token
        String token = jwtUtil.generateToken(user.getEmail());

        // 4. Prepare response data
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("email", user.getEmail());
        return response;
    }

    /**
     * Retrieves user details based on the authenticated email (from the JWT).
     * @param email The email extracted from the security context.
     * @return A map containing the user's details and authentication status.
     */
    public Map<String, Object> getUserInfo(String email) {
        Optional<UserEntity> userOptional = userRepository.findByEmail(email);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "You are authenticated ✅");
        response.put("email", email);
        response.put("authenticated", true);

        // Optional: Get user details from database
        userOptional.ifPresent(user -> response.put("userId", user.getId()));

        return response;
    }
}
