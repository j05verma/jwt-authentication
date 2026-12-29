package com.example.jwt.dto;

import lombok.Data;

@Data
public class RefreshTokenResponse {
    // Newly generated JWT access token
    private String accessToken;
    // Newly generated refresh token
    private String refreshToken;
}
