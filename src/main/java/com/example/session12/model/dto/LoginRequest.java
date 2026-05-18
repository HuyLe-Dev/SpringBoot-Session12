package com.example.session12.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Email không được trống")
    private String email;
    @NotBlank(message = "Password không được trống")
    private String password;
}
