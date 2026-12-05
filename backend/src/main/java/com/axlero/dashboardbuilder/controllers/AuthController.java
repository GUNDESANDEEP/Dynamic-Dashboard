package com.axlero.dashboardbuilder.controllers;

import com.axlero.dashboardbuilder.dto.auth.AuthResponse;
import com.axlero.dashboardbuilder.dto.auth.ForgotPasswordRequest;
import com.axlero.dashboardbuilder.dto.auth.LoginRequest;
import com.axlero.dashboardbuilder.dto.auth.RegisterRequest;
import com.axlero.dashboardbuilder.dto.auth.ResetPasswordRequest;
import com.axlero.dashboardbuilder.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account and returns a JWT token")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticates a user and returns a JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset", description = "Submits a password reset request to platform administrators")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request.usernameOrEmail());
        return ResponseEntity.ok(Map.of(
                "message", "If an account matches that username or email, a password reset request has been sent to the administrator."
        ));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Self-service password reset", description = "Resets user password after verifying matching username and registered email")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPasswordSelfService(request);
        return ResponseEntity.ok(Map.of(
                "message", "Password reset successfully! You can now sign in with your new password."
        ));
    }
}
