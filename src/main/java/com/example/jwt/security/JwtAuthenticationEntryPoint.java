package com.example.jwt.security;

import com.example.jwt.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    // Convert Java objects into JSON
    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException
    )throws IOException {
        //Set HTTP status to 401 Unauthorized
        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        // Set response content type to JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Set response character encoding
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // Set the authentication challenge for Bearer token
        response.setHeader("WWW-Authenticate", "Bearer");

        // Create a common error response
        ApiResponse<Void> apiResponse = ApiResponse.error("Unauthorized access");
        // Convert the response object into JSON
        objectMapper.writeValue(response.getOutputStream(), apiResponse);
    }
}
