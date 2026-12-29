package com.example.jwt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRequest {
    @NotBlank(message = "Username is required")
    private String username;
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Minimum 8 characters required")
    @Pattern(
            regexp = "(?U)^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[\\p{P}\\p{S}])\\S+$",
            message = "Password must contain uppercase, lowercase, digit and special character without spaces"
    )
    private String password;
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    private String email;
}
