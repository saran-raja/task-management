package com.example.taskmanagement.service.impl;

import lombok.RequiredArgsConstructor;

import com.example.taskmanagement.entity.*;
import com.example.taskmanagement.exception.*;
import com.example.taskmanagement.repository.*;
import com.example.taskmanagement.request.*;
import com.example.taskmanagement.response.*;
import com.example.taskmanagement.service.UserService;
import com.example.taskmanagement.utility.JwtUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    // ... existing fields ...

    @Override
    public User getProfile(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found"));
    }

    @Override
    @Transactional
    public User updateProfile(String username, User updateRequest) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found"));
        user.setFirstName(updateRequest.getFirstName());
        user.setLastName(updateRequest.getLastName());
        user.setAvatarUrl(updateRequest.getAvatarUrl());
        user.setUpdatedAt(Instant.now());
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found"));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new AuthException("Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public void initiatePasswordReset(String email) {
        // TODO: Implement password reset flow (send email with token)
        throw new UnsupportedOperationException("Password reset not yet implemented");
    }

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // In-memory failed login tracking (for demo; use cache/redis in prod)
    private final Map<String, Integer> failedAttempts = new HashMap<>();
    private final Map<String, Instant> lockoutExpiry = new HashMap<>();
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION = 15 * 60; // 15 min in seconds



    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AuthException("Email already in use");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AuthException("Username already in use");
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setStatus(User.AccountStatus.ACTIVE);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
        Role userRole = roleRepository.findByName("TEAM_MEMBER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("TEAM_MEMBER");
                    return roleRepository.save(r);
                });
        user.setRoles(Set.of(userRole));
        userRepository.save(user);

        // Email verification token
        String token = UUID.randomUUID().toString();
        EmailVerificationToken evt = new EmailVerificationToken();
        evt.setToken(token);
        evt.setUser(user);
        evt.setExpiryDate(Instant.now().plusSeconds(24*60*60));
        tokenRepository.save(evt);
        // TODO: Send email with token (out of scope for now)
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken evt = tokenRepository.findByToken(token)
                .orElseThrow(() -> new AuthException("Invalid verification token"));
        if (evt.getExpiryDate().isBefore(Instant.now())) {
            throw new AuthException("Token expired");
        }
        User user = evt.getUser();
        user.setStatus(User.AccountStatus.ACTIVE);
        userRepository.save(user);
        tokenRepository.delete(evt);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String key = request.getUsernameOrEmail().toLowerCase();
        if (lockoutExpiry.containsKey(key) && lockoutExpiry.get(key).isAfter(Instant.now())) {
            throw new AccountLockedException("Account locked. Try again later.");
        }
        Optional<User> userOpt = userRepository.findByEmail(request.getUsernameOrEmail());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByUsername(request.getUsernameOrEmail());
        }
        if (userOpt.isEmpty()) {
            incrementFailedAttempts(key);
            throw new AuthException("Invalid credentials");
        }
        User user = userOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            incrementFailedAttempts(key);
            throw new AuthException("Invalid credentials");
        }
        if (user.getStatus() != User.AccountStatus.ACTIVE) {
            throw new AuthException("Account not active");
        }
        resetFailedAttempts(key);
        String accessToken = jwtUtil.generateToken(user.getId().toString());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId().toString());
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new AuthException("Invalid refresh token");
        }
        String userId = jwtUtil.getSubject(refreshToken);
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new AuthException("User not found"));
        String accessToken = jwtUtil.generateToken(user.getId().toString());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId().toString());
        return new AuthResponse(accessToken, newRefreshToken);
    }

    private void incrementFailedAttempts(String key) {
        int attempts = failedAttempts.getOrDefault(key, 0) + 1;
        failedAttempts.put(key, attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            lockoutExpiry.put(key, Instant.now().plusSeconds(LOCKOUT_DURATION));
            failedAttempts.put(key, 0);
        }
    }

    private void resetFailedAttempts(String key) {
        failedAttempts.put(key, 0);
        lockoutExpiry.remove(key);
    }
}
