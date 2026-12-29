package com.example.jwt.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    // Actual response data
    private T data;
    // Success or error message
    private String message;

    // Return successful response
    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(data, message);
    }
    // Return error response
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(null, message);
    }

}
