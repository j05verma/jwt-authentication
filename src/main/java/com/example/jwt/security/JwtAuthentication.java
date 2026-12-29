package com.example.jwt.security;

import com.example.jwt.common.Role;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.List;

public class JwtAuthentication extends AbstractAuthenticationToken {
    // JWT received from the client
    private final String token;

    // User ID extracted from the verified JWT
    private final String userId;

    // Constructor for unauthenticated requests
    public JwtAuthentication(String token) {
        // No authorities before token verification
        super(Collections.emptyList());
        // Store the received JWT
        this.token = token;
        // User ID is not verified yet
        this.userId = null;
        // Mark authentication as false
        super.setAuthenticated(false);
    }

    // Constructor for successfully authenticated users
    public JwtAuthentication(String userId, Role role) {
        // Assign authority using the verified user role
        super(List.of(new SimpleGrantedAuthority(role.name())));

        // Store the verified user ID
        this.userId = userId;

        // Raw JWT is no longer required
        this.token = null;

        // Mark authentication as successful
        super.setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        // Return the JWT before authentication
        return token;
    }

    @Override
    public @Nullable Object getPrincipal() {
        // Return the authenticated user ID
        return userId;
    }

    @Override
    public void setAuthenticated(boolean authenticated)  {
        // Prevent an unverified object from becoming trusted
        if (authenticated) {
            throw  new IllegalArgumentException(
                    "Cannot mark an unverified token as authenticated"
            );
        }
        super.setAuthenticated(false);
    }

}
