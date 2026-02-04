package com.example.demo.dto;

// LoginResponse.java
import lombok.Data;

@Data
public class LoginResponse {
    private Long userId;
    private String username;
    private String token;
    private String tokenType = "Bearer";
}
