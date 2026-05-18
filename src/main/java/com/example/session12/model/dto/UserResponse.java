package com.example.session12.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder // Dùng Builder Pattern để khởi tạo object cho Clean Code
public class UserResponse {
    private Long id;
    private String email;
    private String phone;
    private String role;
}
