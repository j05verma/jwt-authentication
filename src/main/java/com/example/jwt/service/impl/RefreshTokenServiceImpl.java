package com.example.jwt.service.impl;

import com.example.jwt.common.exception.InvalidRefreshTokenException;
import com.example.jwt.dto.RefreshTokenResponse;
import com.example.jwt.model.RefreshToken;
import com.example.jwt.model.User;
import com.example.jwt.repository.RefreshTokenRepository;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.security.JwtTokenService;
import com.example.jwt.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    // Service responsible for generating JWT access tokens
    private final JwtTokenService jwtTokenService;
    // Used for atomic token rotation and revocation
    private final MongoTemplate mongoTemplate;

    // Cryptographically secure random number generator
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // Refresh token validity in milliseconds
    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    // Generate and store a new refresh token
    @Override
    public String generateRefreshToken(String userId) {
        // Generate a secure random refresh token
        String token = generateSecureToken();
        // Create a new refresh token document
        RefreshToken refreshToken = new RefreshToken();

        // Associate the refresh token with the user
        refreshToken.setUserId(userId);

        // Store only the SHA-256 hash instead of the original token
        refreshToken.setTokenHash(hashToken(token));

        // Calculate the expiration time using UTC
        refreshToken.setExpiredAt(
                Instant.now().plusMillis(refreshTokenExpiration)
        );
        // Mark the newly generated token as active
        refreshToken.setRevoked(false);
        // Save the refresh token document in MongoDB
        refreshTokenRepository.save(refreshToken);
        // Return the original token to the client
        return token;
    }

    // Validate and rotate the existing refresh token
    @Override
    public RefreshTokenResponse refreshToken(String refreshToken) {
        // Validate the received refresh token
        validateTokenRequest(refreshToken);
        // Generate the hash for database lookup
        String tokenHash = hashToken(refreshToken);
        // Find the existing refresh token using its hash
        RefreshToken existingToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException("Invalid refresh token")
                );

        // Check whether the token is expired or revoked
        validateRefreshToken(existingToken);

        // Find the associated user and ensure the user is not deleted
        User user = userRepository.findById(existingToken.getUserId())
                .filter(existingUser -> !existingUser.isDeleted())
                .orElseThrow(() ->
                        new InvalidRefreshTokenException("Invalid refresh token")
                );

        // Generate a new secure refresh token
        String newRefreshToken = generateSecureToken();

        // Generate a new JWT using the current user details and role
        String newAccessToken = jwtTokenService.generateAccessToken(user);

        // Get the current UTC time
        Instant now = Instant.now();

        // Match the existing token only if:
        // 1. Document ID matches
        // 2. Original token hash matches
        // 3. Token is not revoked
        // 4. Token has not expired
        Query query = new Query(
                Criteria.where("id").is(existingToken.getId())
                        .and("tokenHash").is(tokenHash)
                        .and("revoked").is(false)
                        .and("expiredAt").gt(now)
        );

        // Prepare the atomic update:
        // Replace the old hash with the new token hash
        // Extend the expiration time
        // Update the last modified time
        Update update = new Update()
                .set("tokenHash", hashToken(newRefreshToken))
                .set("expiredAt", now.plusMillis(refreshTokenExpiration))
                .set("updatedTime", LocalDateTime.now());

        // Atomically find and update the refresh token document
        // This prevents multiple concurrent requests from
        // successfully rotating the same refresh token
        RefreshToken updatedToken = mongoTemplate.findAndModify(
                query,
                update,
                RefreshToken.class
        );

        // Reject the request if the token no longer matches
        // It may have already been rotated, revoked or expired
        if (updatedToken == null) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        // Create the response containing both new tokens
        RefreshTokenResponse response = new RefreshTokenResponse();

        // Set the newly generated JWT access token
        response.setAccessToken(newAccessToken);

        // Set the newly generated refresh token
        response.setRefreshToken(newRefreshToken);

        // Return the new tokens to the client
        return response;
    }

    // Revoke the refresh token during logout
    @Override
    public void revokeRefreshToken(String refreshToken) {
        // Validate the received refresh token
        validateTokenRequest(refreshToken);

        // Generate the hash for database lookup
        String tokenHash = hashToken(refreshToken);

        // Find the matching refresh token that is not revoked
        Query query = new Query(
                Criteria.where("tokenHash").is(tokenHash)
                        .and("revoked").is(false)
        );

        // Mark the refresh token as revoked
        // Update the last modified time
        Update update = new Update()
                .set("revoked", true)
                .set("updatedTime", LocalDateTime.now());

        // Atomically revoke the matching refresh token
        // Repeated logout requests do not change an already revoked token
        mongoTemplate.updateFirst(
                query,
                update,
                RefreshToken.class
        );
    }

    //------------------- HELPER METHOD ------------------//


    // Validate the refresh token received from the client
    private void validateTokenRequest(String refreshToken) {
        // Reject null, empty or whitespace-only tokens
        if (!StringUtils.hasText(refreshToken)){
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }
    }

    // Validate refresh token expiration and revoked status
    private void  validateRefreshToken(RefreshToken  refreshToken){
        // Reject the refresh token if:
        // 1. Token is already revoked
        // 2. Expiration time is missing
        // 3. Token has expired

        if (refreshToken.isRevoked()
                || refreshToken.getExpiredAt() == null
                || !refreshToken.getExpiredAt().isAfter(Instant.now())
        ){
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }
    }

    // Generate a cryptographically secure random refresh token
    private String generateSecureToken() {
        // Create a byte array of 32 bytes (256 bits)
        byte[] tokenBytes = new byte[32];
        // Fill the byte array with secure random values
        SECURE_RANDOM.nextBytes(tokenBytes);

        // Convert random bytes into a URL-safe Base64 string
        // Remove unnecessary Base64 padding characters
        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);
    }

    // Generate the SHA-256 hash of a refresh token
    private String hashToken(String token) {
        try {
            // Initialize the SHA-256 hashing algorithm
            MessageDigest messageDigest =
                    MessageDigest.getInstance("SHA-256");

            // Convert the token into bytes and generate its hash
            byte[] hashedBytes = messageDigest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );
            // Convert the hashed bytes into a hexadecimal string
            return HexFormat.of().formatHex(hashedBytes);
        }catch (NoSuchAlgorithmException e) {

            // Handle an unexpected hashing algorithm configuration failure
            throw new IllegalStateException(
                    "Unable to hash refresh token", e
            );
        }
    }
}
