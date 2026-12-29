package com.example.jwt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    // Bearer token prefix
    private static final String BEARER_PREFIX = "Bearer ";

    // Manager responsible for authentication
    private final AuthenticationManager authenticationManager;

    // Handler responsible for authentication failures
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain
    ) throws ServletException, IOException {
        // Extract Authorization header
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        // Continue the request if Authorization header is missing
        if(!StringUtils.hasText(authorizationHeader)){
            filterChain.doFilter(request,response);
            return;
        }

        try {

            // Validate Bearer token format
            if (!StringUtils.startsWithIgnoreCase(authorizationHeader, BEARER_PREFIX)) {
                throw new BadCredentialsException("Invalid authorization header");
            }
            // Extract JWT by removing the Bearer prefix
            String token = authorizationHeader.substring(BEARER_PREFIX.length());
            // Create an unauthenticated object
            JwtAuthentication jwtAuthentication = new JwtAuthentication(token);
            // Authenticate the JWT using AuthenticationManager
            Authentication authentication = authenticationManager.authenticate(jwtAuthentication);
            // Create an empty security context
            SecurityContext  securityContext = SecurityContextHolder.createEmptyContext();
            // Store the authenticated user
            securityContext.setAuthentication(authentication);
            // Set the security context for the current request
            SecurityContextHolder.setContext(securityContext);
        }catch (AuthenticationException e){
            // Clear authentication information
            SecurityContextHolder.clearContext();
            // Return 401 Unauthorized response
            jwtAuthenticationEntryPoint.commence(request, response,e);
            // Stop further request processing
            return;
        }

        // Continue the request after successful authentication
        filterChain.doFilter(request,response);
    }
}
