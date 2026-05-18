package com.example.session12.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoleUpdateRequest {
    @NotBlank(message = "Quyền (Role) không được để trống")
    private String role; // Gửi lên "ADMIN", "STAFF" hoặc "USER"
}
