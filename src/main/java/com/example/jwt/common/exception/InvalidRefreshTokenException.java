package com.example.jwt.common.exception;

public class InvalidRefreshTokenException extends RuntimeException {

    // Initialize exception with a custom error message
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}