package com.productiveflow.controller;

import com.productiveflow.dto.LoginRequest;
import com.productiveflow.dto.RegisterRequest;
import com.productiveflow.dto.ResetPasswordRequest;
import com.productiveflow.dto.AuthResponse;
import com.productiveflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        try {
            // Basic validation
            if (registerRequest.getUsername() == null || registerRequest.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Username is required!"));
            }
            
            if (registerRequest.getEmail() == null || registerRequest.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Email is required!"));
            }
            
            if (registerRequest.getPassword() == null || registerRequest.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body(new AuthResponse("Password must be at least 6 characters!"));
            }

            AuthResponse response = userService.registerUser(registerRequest);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            // Basic validation
            if (loginRequest.getUsernameOrEmail() == null || loginRequest.getUsernameOrEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Username or email is required!"));
            }
            
            if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Password is required!"));
            }

            AuthResponse response = userService.authenticateUser(loginRequest);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse("Login failed: " + e.getMessage()));
        }
    }

    @PostMapping("/reset-password-request")
    public ResponseEntity<?> initiatePasswordReset(@RequestParam String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Email is required!"));
            }

            AuthResponse response = userService.initiatePasswordReset(email);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse("Password reset request failed: " + e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest resetRequest) {
        try {
            // Basic validation
            if (resetRequest.getEmail() == null || resetRequest.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Email is required!"));
            }
            
            if (resetRequest.getToken() == null || resetRequest.getToken().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new AuthResponse("Reset token is required!"));
            }
            
            if (resetRequest.getNewPassword() == null || resetRequest.getNewPassword().length() < 6) {
                return ResponseEntity.badRequest().body(new AuthResponse("New password must be at least 6 characters!"));
            }

            AuthResponse response = userService.resetPassword(resetRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse("Password reset failed: " + e.getMessage()));
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        // This endpoint can be used to validate if a token is still valid
        // The JWT filter will handle the actual validation
        return ResponseEntity.ok(new AuthResponse("Token is valid"));
    }
}
