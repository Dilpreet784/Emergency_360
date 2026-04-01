package com.emergency360.controller;

import com.emergency360.dto.AuthResponse;
import com.emergency360.dto.LoginRequest;
import com.emergency360.dto.RegisterRequest;
import com.emergency360.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Handles user registration and login.
 *
 * POST /auth/register  → create account
 * POST /auth/login     → validate credentials & return user info
 *
 * Both endpoints are public (no authentication required).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * Register a new user.
     *
     * Request body:
     * {
     *   "name":     "Alice",
     *   "email":    "alice@example.com",
     *   "password": "secret123",
     *   "role":     "USER"          ← USER | RESPONDER | ADMIN
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login with email and password.
     *
     * Request body:
     * {
     *   "email":    "alice@example.com",
     *   "password": "secret123"
     * }
     *
     * Note: After login, include credentials in every subsequent request
     * as HTTP Basic Auth header:
     *   Authorization: Basic base64(email:password)
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }
}
