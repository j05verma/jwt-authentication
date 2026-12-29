package com.example.jwt.dto;

import lombok.Data;

@Data
public class LoginResponse {
    // JWT access token for accessing private APIs
    private String accessToken;

    // Refresh token for generating new access tokens
    private String refreshToken;

    // Authenticated user details
    private UserResponse user;
}
