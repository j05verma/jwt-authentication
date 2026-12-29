package com.example.jwt.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RefreshTokenRequest {

    // Refresh token received from the client
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}
