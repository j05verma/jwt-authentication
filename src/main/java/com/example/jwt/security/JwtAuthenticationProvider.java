package com.example.jwt.security;

import com.example.jwt.common.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationProvider implements AuthenticationProvider {
    // Service used to verify JWT tokens
    private final JwtTokenService jwtTokenService;

    @Override
    public @Nullable Authentication authenticate(Authentication authentication)  {
        // Extract JWT from the unauthenticated objec
        if (!(authentication.getCredentials() instanceof String token)
                || !StringUtils.hasText(token)) {

            throw new BadCredentialsException("Invalid JWT credentials");
        }
        try {
            // Verify JWT and extract claims
            Claims claims = jwtTokenService.extractClaims(token);
            // Extract user ID
            String userId = claims.getSubject();
            // Extract user role
            String role = claims.get("role", String.class);
            // Validate required JWT claims
            if(!StringUtils.hasText(userId)
                    || !StringUtils.hasText(role)
                    || claims.getExpiration() == null
            ){
                throw new BadCredentialsException("Invalid JWT claims");
            }
            // Validate supported user roles
            Role userRole = Role.valueOf(role);
             // Return successfully authenticated user
            return new JwtAuthentication(userId, userRole);

        }catch (JwtException | IllegalArgumentException e){
            // Reject invalid or expired JWT tokens
            throw  new  BadCredentialsException(
                    "Invalid or expired JWT token", e
            );
        }
    }

    // Check whether this provider supports the authentication type
    @Override
    public boolean supports(Class<?> authentication) {
        return JwtAuthentication.class.equals(authentication);
    }
}
