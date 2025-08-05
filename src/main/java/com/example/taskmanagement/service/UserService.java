package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.User;
import java.util.UUID;

import com.example.taskmanagement.request.RegisterRequest;
import com.example.taskmanagement.request.LoginRequest;
import com.example.taskmanagement.response.AuthResponse;

public interface UserService {
    User getProfile(String username);
    User updateProfile(String username, User updateRequest);
    void deleteUser(UUID id);
    void changePassword(String username, String oldPassword, String newPassword);
    void initiatePasswordReset(String email);
    void register(RegisterRequest request);
    void verifyEmail(String token);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
}
