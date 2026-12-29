package com.example.jwt.repository;

import com.example.jwt.model.RefreshToken;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String> {
    // Find refresh token using its hash
    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
