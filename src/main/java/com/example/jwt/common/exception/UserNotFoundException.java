package com.example.jwt.common.exception;

public class UserNotFoundException extends RuntimeException{
    // Initialize exception with an error message
    public UserNotFoundException(String message) {
        super(message);
    }
}
