package com.example.jwt.controller;

import com.example.jwt.common.dto.ApiResponse;
import com.example.jwt.dto.UserResponse;
import com.example.jwt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/private/api/v1/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    // Get authenticated user profile
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(
            Authentication authentication){

        // Get user ID from authenticated principal
        String userId = authentication.getName();

        // Return authenticated user details
        return ResponseEntity.ok(
                ApiResponse.ok(
                        userService.getUserProfile(userId),
                        "User profile fetched successfully"
                )
        );
    }
}
