package com.example.jwt.common.exception;

public class BadRequestException extends RuntimeException{
    // Initialize exception with an error message
    public BadRequestException(String message) {
        super(message);
    }
}
