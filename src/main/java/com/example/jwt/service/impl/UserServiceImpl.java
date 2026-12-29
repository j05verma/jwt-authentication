package com.example.jwt.service.impl;

import com.example.jwt.common.Role;
import com.example.jwt.common.exception.BadRequestException;
import com.example.jwt.common.exception.UserNotFoundException;
import com.example.jwt.dto.UserRequest;
import com.example.jwt.dto.UserResponse;
import com.example.jwt.model.User;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse registerUser(UserRequest userRequest) {
        // Validate user registration request
        validateUserRequest(userRequest);
        User user = new User();

        // Set normalized user details
        user.setUsername(normalizeUsername(userRequest.getUsername()));
        user.setEmail(normalizeEmail(userRequest.getEmail()));

        // Hash password before saving
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));

        // Assign default role
        user.setRole(Role.ROLE_USER);

        // Mark user as not deleted
        user.setDeleted(false);
        try {
            User savedUser = userRepository.save(user);
            return mapToUserResponse(savedUser);
        }catch (DuplicateKeyException e){
            // Handle concurrent duplicate email registration
            throw new BadRequestException("Email already registered");
        }

    }

    @Override
    public UserResponse getUserProfile(String userId) {
        // Find user and check deleted status
        User user = userRepository.findById(userId)
                .filter(existingUser -> !existingUser.isDeleted())
                .orElseThrow(
                        () ->
                                new UserNotFoundException("User not found")
                );
        // Convert user into response DTO
        return mapToUserResponse(user);
    }


    //------------------- HELPER METHOD ------------------//

    // Validate user registration request
    private void validateUserRequest(UserRequest userRequest) {
        // validate username
        if(!StringUtils.hasText(userRequest.getUsername())) {
            throw new BadRequestException("Username is required");
        }

        // Validate email
        if (!StringUtils.hasText(userRequest.getEmail())) {
           throw new BadRequestException("Email is required");
        }

        // Validate password
        if (!StringUtils.hasText(userRequest.getPassword())) {
            throw new BadRequestException("Password is required");
        }

        // Validate BCrypt password length limit
        if (userRequest.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException(
                   "Password must not exceed 72 bytes"
            );
        }

        // Check whether email already exists
        if (userRepository.existsByEmail(
                normalizeEmail(userRequest.getEmail()))) {
            throw new BadRequestException("Email already registered");
        }

    }

    // Normalize username
    private String normalizeUsername(String username) {
        return username.trim().replaceAll("\\s+", " ");
    }

    // Normalize email into lowercase
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Convert User entity into UserResponse DTO
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());

        return response;
    }
}
