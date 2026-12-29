package com.example.jwt.controller;

import com.example.jwt.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/private/api/admin/v1")
public class AdminController {

    // Get admin dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<String>> getDashboard(){
        // Return admin dashboard response
        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Welcome to Admin Dashboard",
                        "Dashboard fetched successfully"
                )
        );
    }
}
