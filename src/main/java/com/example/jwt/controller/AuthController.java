package com.example.jwt.controller;

import com.example.jwt.common.dto.ApiResponse;
import com.example.jwt.dto.*;
import com.example.jwt.service.AuthService;
import com.example.jwt.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/api/v1/auth")
public class AuthController {
    private final UserService userService;
    private final AuthService authService;

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(
            @Valid @RequestBody UserRequest userRequest){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(
                        userService.registerUser(userRequest),
                        "User registered successfully"
                ));
    }

    // Authenticate user and generate JWT token
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>>  login(
            @Valid @RequestBody LoginRequest loginRequest){
        return ResponseEntity.ok(
                ApiResponse.ok(
                        authService.login(loginRequest),
                        "Login successful"
                )
        );
    }

    // Generate new access and refresh tokens
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {

        return ResponseEntity.ok(ApiResponse.ok(
                authService.refreshToken(refreshTokenRequest),
                "Token refreshed successfully"
        ));
    }

    // Revoke refresh token during user logout
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {

        // Invalidate the refresh token
        authService.logout(refreshTokenRequest);

        // Return successful logout response
        return ResponseEntity.ok(ApiResponse.ok(
                null,
                "Logout successful"
        ));
    }
}
