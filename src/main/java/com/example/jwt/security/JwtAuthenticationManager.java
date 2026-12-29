package com.example.jwt.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationManager implements AuthenticationManager {
    // Provider responsible for JWT authentication
    private final JwtAuthenticationProvider jwtAuthenticationProvider;

    @Override
    public Authentication authenticate(Authentication authentication) {
        // Check whether the provider supports this authentication type
        if(!jwtAuthenticationProvider.supports(authentication.getClass())) {
            throw new ProviderNotFoundException("Unsupported authentication type");
        }

        // Delegate authentication to the provider
        Authentication authenticatedUser = jwtAuthenticationProvider.authenticate(authentication);
        // Check whether authentication was successful
        if (authenticatedUser == null
                || !authenticatedUser.isAuthenticated()
        ) {
            throw new BadCredentialsException( "Unable to authenticate user");
        }
        // Return successfully authenticated user
        return authenticatedUser;
    }
}
