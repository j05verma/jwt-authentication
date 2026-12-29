package com.example.jwt.security;

import com.example.jwt.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper objectMapper;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {
        // Set HTTP status to 403 Forbidden
        response.setStatus(HttpStatus.FORBIDDEN.value());

        // Set response content type to JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Set response character encoding
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // Create error response
        ApiResponse<Void> apiResponse =
                ApiResponse.error("Access denied");

        // Write JSON response
        objectMapper.writeValue(response.getOutputStream(), apiResponse);

    }
}
