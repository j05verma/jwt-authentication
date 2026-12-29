package com.example.jwt.service;

import com.example.jwt.dto.RefreshTokenResponse;

public interface RefreshTokenService {
    // Generate and store a new refresh token
    String generateRefreshToken(String userId);

    // Validate and rotate the refresh token
    RefreshTokenResponse refreshToken(String refreshToken);

    // Revoke the refresh token during logout
    void revokeRefreshToken(String refreshToken);
}
