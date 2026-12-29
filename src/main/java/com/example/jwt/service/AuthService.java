package com.example.jwt.service;

import com.example.jwt.dto.LoginRequest;
import com.example.jwt.dto.LoginResponse;
import com.example.jwt.dto.RefreshTokenRequest;
import com.example.jwt.dto.RefreshTokenResponse;

public interface AuthService {
    // Authenticate user and generate JWT access token
    LoginResponse login(LoginRequest loginRequest);

    // Generate new access and refresh tokens
    RefreshTokenResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    // Revoke refresh token during user logout
    void logout(RefreshTokenRequest refreshTokenRequest);
}
