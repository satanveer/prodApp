package com.productiveflow.service;

import com.productiveflow.dto.LoginRequest;
import com.productiveflow.dto.RegisterRequest;
import com.productiveflow.dto.ResetPasswordRequest;
import com.productiveflow.dto.AuthResponse;
import com.productiveflow.model.User;
import com.productiveflow.repository.UserRepository;
import com.productiveflow.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));
        return user;
    }

    public AuthResponse registerUser(RegisterRequest registerRequest) {
        // Check if username already exists
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return new AuthResponse("Username is already taken!");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return new AuthResponse("Email is already in use!");
        }

        // Create new user
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setCreatedAt(LocalDateTime.now());

        User result = userRepository.save(user);

        // Generate JWT token
        Authentication auth = new UsernamePasswordAuthenticationToken(result, null, result.getAuthorities());
        String jwt = jwtUtils.generateJwtToken(auth);

        return new AuthResponse(jwt, result.getUsername(), result.getEmail());
    }

    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        try {
            // Load user by username or email
            User user = userRepository.findByUsernameOrEmail(
                loginRequest.getUsernameOrEmail(),
                loginRequest.getUsernameOrEmail()
            ).orElseThrow(() -> new UsernameNotFoundException("User not found"));

            // Check password
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return new AuthResponse("Invalid username or password!");
            }

            // Create authentication object and generate JWT
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities()
            );
            String jwt = jwtUtils.generateJwtToken(authentication);

            return new AuthResponse(jwt, user.getUsername(), user.getEmail());
        } catch (Exception e) {
            return new AuthResponse("Invalid username or password!");
        }
    }

    public AuthResponse initiatePasswordReset(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (!userOptional.isPresent()) {
            return new AuthResponse("User not found with email: " + email);
        }

        User user = userOptional.get();
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(24)); // Token expires in 24 hours

        userRepository.save(user);

        // In a real application, you would send an email with the reset token
        // For now, we'll just return a success message
        return new AuthResponse("Password reset token generated. Check your email for instructions.");
    }

    public AuthResponse resetPassword(ResetPasswordRequest resetRequest) {
        Optional<User> userOptional = userRepository.findByResetToken(resetRequest.getToken());
        if (!userOptional.isPresent()) {
            return new AuthResponse("Invalid reset token!");
        }

        User user = userOptional.get();
        
        // Check if token has expired
        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            return new AuthResponse("Reset token has expired!");
        }

        // Check if email matches
        if (!user.getEmail().equals(resetRequest.getEmail())) {
            return new AuthResponse("Email does not match!");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(resetRequest.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);

        userRepository.save(user);

        return new AuthResponse("Password has been reset successfully!");
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
