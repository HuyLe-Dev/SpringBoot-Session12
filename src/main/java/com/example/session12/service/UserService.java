package com.example.session12.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.session12.model.dto.RoleUpdateRequest;
import com.example.session12.model.dto.UserResponse;
import com.example.session12.model.entity.User;
import com.example.session12.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // Danh sách các quyền hợp lệ
    private final List<String> ALLOWED_ROLES = Arrays.asList("ROLE_USER", "ROLE_STAFF", "ROLE_ADMIN");

    // Hàm tiện ích: Map Entity -> DTO
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();
    }

    // 1. Lấy thông tin bản thân (API /me)
    public UserResponse getMyInfo() {
        // Lấy Email từ Token đang nằm trong SecurityContext
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản"));
                
        return mapToResponse(currentUser);
    }

    // 2. Cập nhật quyền (Chỉ Admin)
    @Transactional
    public UserResponse updateUserRole(Long userId, RoleUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User với ID: " + userId));

        // Chuẩn hóa chuỗi gửi lên (Đảm bảo có tiền tố ROLE_)
        String newRole = request.getRole().toUpperCase();
        if (!newRole.startsWith("ROLE_")) {
            newRole = "ROLE_" + newRole;
        }

        // Validate xem quyền có hợp lệ không
        if (!ALLOWED_ROLES.contains(newRole)) {
            throw new IllegalArgumentException("Quyền không hợp lệ! Chỉ chấp nhận USER, STAFF, ADMIN");
        }

        user.setRole(newRole);
        return mapToResponse(userRepository.save(user));
    }
}