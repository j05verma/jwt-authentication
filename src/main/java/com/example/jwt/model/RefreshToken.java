package com.example.jwt.model;

import com.example.jwt.common.BaseEntity;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "refreshTokens")
public class RefreshToken extends BaseEntity {
    @Id
    private String id;
    // ID of the authenticated user
    private String userId;
    // Store hashed refresh token
    private String tokenHash;
    // Refresh token expiration time
    private Instant expiredAt;
    // Check whether the token is revoked
    private boolean revoked;
}
