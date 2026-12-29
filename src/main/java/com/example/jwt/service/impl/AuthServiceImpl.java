package com.example.jwt.service.impl;

import com.example.jwt.dto.*;
import com.example.jwt.model.User;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.security.JwtTokenService;
import com.example.jwt.service.AuthService;
import com.example.jwt.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    // Service responsible for refresh token management
    private final RefreshTokenService refreshTokenService;


    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // Validate login request
        validateLoginRequest(loginRequest);

        // Normalize email
        String email = normalizeEmail(loginRequest.getEmail());

        // Find user using email and deleted status
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password")
                );

        // Verify password against stored hashed password
        if (!passwordEncoder.matches(
                loginRequest.getPassword(), user.getPassword())){
            throw  new  BadCredentialsException("Invalid email or password");
        }

        // Generate JWT access token
        String accessToken = jwtTokenService.generateAccessToken(user);

        // Generate refresh token and store its hash in MongoDB
        String refreshToken = refreshTokenService
                .generateRefreshToken(user.getId());

        // Create login response
        LoginResponse response = new LoginResponse();

        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUser(mapToUserResponse(user));
        return response;
    }

    // Generate new access and refresh tokens
    @Override
    public RefreshTokenResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        // Delegate token validation and rotation to refresh token service
        return refreshTokenService.refreshToken(
                refreshTokenRequest.getRefreshToken()
        );
    }

    // Revoke refresh token during logout
    @Override
    public void logout(RefreshTokenRequest refreshTokenRequest) {
        // Invalidate the refresh token stored in MongoDB
        refreshTokenService.revokeRefreshToken(
                refreshTokenRequest.getRefreshToken()
        );
    }


    //------------------- HELPER METHOD ------------------//

    // Validate user login request
    private void validateLoginRequest(LoginRequest loginRequest) {
        // Validate email
        if (!StringUtils.hasText(loginRequest.getEmail())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Validate password
        if (!StringUtils.hasText(loginRequest.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Validate BCrypt password length limit
        if (loginRequest.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72
        ){
            throw new BadCredentialsException("Invalid email or password");
        }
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
