package com.example.session12.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.session12.model.dto.RoleUpdateRequest;
import com.example.session12.model.dto.UserResponse;
import com.example.session12.model.response.ApiResponse;
import com.example.session12.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Bất kỳ ai có Token đều gọi được (Không cần @PreAuthorize vì đã check Authenticated ở config)
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile() {
        UserResponse myInfo = userService.getMyInfo();
        return ResponseEntity.ok(new ApiResponse<>(200, "Thông tin cá nhân", myInfo));
    }

    // CHỈ ADMIN MỚI ĐƯỢC GỌI API NÀY
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> changeUserRole(
            @PathVariable Long id, 
            @Valid @RequestBody RoleUpdateRequest request) {
            
        UserResponse updatedUser = userService.updateUserRole(id, request);
        return ResponseEntity.ok(new ApiResponse<>(200, "Cập nhật quyền thành công", updatedUser));
    }
}
