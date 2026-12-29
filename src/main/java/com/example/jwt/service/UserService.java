package com.example.jwt.service;

import com.example.jwt.dto.UserRequest;
import com.example.jwt.dto.UserResponse;

public interface UserService {
    UserResponse registerUser(UserRequest userRequest);
    // Get user profile using user ID
    UserResponse getUserProfile(String userId);
}
