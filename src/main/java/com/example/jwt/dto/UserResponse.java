package com.example.jwt.dto;

import com.example.jwt.common.Role;
import lombok.Data;

@Data
public class UserResponse {
    private String id;
    private String username;
    private String email;
    private Role role;
}
