package com.example.jwt.model;

import com.example.jwt.common.BaseEntity;
import com.example.jwt.common.Role;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@Document(collection = "users")
public class User extends BaseEntity {
    @Id
    private String id;
    private String username;
    private String password;
    private String email;
    private Role role;
    private boolean deleted;
}
