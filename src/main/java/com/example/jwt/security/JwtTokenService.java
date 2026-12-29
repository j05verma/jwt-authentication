package com.example.jwt.security;

import com.example.jwt.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtTokenService {
    // Secret key used to sign and verify JWT tokens
    private final SecretKey secretKey;
    // Access token validity in milliseconds
    private final long accessTokenExpiration;

    // Initialize secret key and token expiration at application startup
    public JwtTokenService(
           @Value("${app.jwt.secret}") String secret,
           @Value("${app.jwt.access-token-expiration}") long accessTokenExpiration
    ) {
        // Convert Base64 secret into a signing key
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        // Store access token validity in milliseconds
        this.accessTokenExpiration = accessTokenExpiration;
    }

    // Generate a JWT access token after successful login
    public String generateAccessToken(User user) {
        // Get current time
        Date now = new Date();
        // Calculate token expiration time
        Date expiration = new Date(now.getTime() + accessTokenExpiration);
        // Generate signed JWT access token
        return Jwts.builder()
                // Store user ID as the subject of the token
                .subject(user.getId())
                // Store user role as a custom claim
                .claim("role", user.getRole().name())
                // Set the token creation time
                .issuedAt(now)
                // Set the token expiration time
                .expiration(expiration)
                // Sign the token using secret key and HS256 algorithm
                .signWith(secretKey, Jwts.SIG.HS256)
                // Convert the JWT into a compact String
                .compact();
    }

    // Verify the JWT token and extract its claims
    public Claims extractClaims(String token) {
        // Create a JWT parser
        return Jwts.parser()
                // Provide the secret key for signature verification
                .verifyWith(secretKey)
                // Build the configured JWT parser
                .build()
                // Parse the token and verify signature and expiration
                .parseSignedClaims(token)
                // Return the verified payload containing claims
                .getPayload();
    }
}
