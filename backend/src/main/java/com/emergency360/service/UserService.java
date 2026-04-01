package com.emergency360.service;

import com.emergency360.dto.AuthResponse;
import com.emergency360.dto.LoginRequest;
import com.emergency360.dto.RegisterRequest;
import com.emergency360.entity.User;
import com.emergency360.exception.BadRequestException;
import com.emergency360.exception.ResourceNotFoundException;
import com.emergency360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Handles user registration and login.
 *
 * Note: "login" here just validates credentials and returns user info.
 * The actual HTTP Basic authentication is handled by Spring Security.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ── Register ──────────────────────────────────────────────────────────────

    /**
     * Creates a new user account.
     * Throws BadRequestException if the email is already taken.
     */
    public AuthResponse register(RegisterRequest request) {
        // 1. Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException(
                    "Email already in use: " + request.getEmail());
        }

        // 2. Build & save the user (password is BCrypt-hashed)
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User saved = userRepository.save(user);

        return toAuthResponse(saved, "Registration successful");
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Validates credentials and returns user info.
     * Spring Security handles the actual authentication filter;
     * this method is used by the login endpoint to return user details.
     */
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account found with email: " + request.getEmail()));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Incorrect password");
        }

        return toAuthResponse(user, "Login successful");
    }

    // ── Helper: Entity → DTO ──────────────────────────────────────────────────

    private AuthResponse toAuthResponse(User user, String message) {
        return AuthResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .message(message)
                .build();
    }
}
