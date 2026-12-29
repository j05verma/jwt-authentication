package com.example.jwt.common;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class BaseEntity {
    private String createdBy = "system";
    private String updatedBy = "system";
    private LocalDateTime createdTime = LocalDateTime.now();
    private LocalDateTime updatedTime = LocalDateTime.now();
}
