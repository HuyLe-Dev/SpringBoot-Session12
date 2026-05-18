package com.example.session12.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.session12.model.dto.OrderRequest;
import com.example.session12.model.entity.Order;
import com.example.session12.model.response.ApiResponse;
import com.example.session12.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // CHỈ CUSTOMER (ROLE_USER) được đặt hàng
    @PreAuthorize("hasRole('USER')")
    @PostMapping
    public ResponseEntity<ApiResponse<Order>> createOrder(@Valid @RequestBody OrderRequest request) {
        Order order = orderService.createOrder(request);
        return ResponseEntity.ok(new ApiResponse<>(201, "Đặt hàng thành công", order));
    }

    // CHỈ CUSTOMER (ROLE_USER) xem lịch sử của mình
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Order>>> getMyOrders() {
        return ResponseEntity.ok(new ApiResponse<>(200, "Lịch sử đơn hàng", orderService.getMyOrders()));
    }

    // STAFF VÀ ADMIN xem tất cả
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<Order>>> getAllOrders() {
        return ResponseEntity.ok(new ApiResponse<>(200, "Tất cả đơn hàng", orderService.getAllOrders()));
    }

    // CHỈ STAFF mới được đổi trạng thái
    @PreAuthorize("hasRole('STAFF')")
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Order>> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Order order = orderService.updateStatus(id, status);
        return ResponseEntity.ok(new ApiResponse<>(200, "Cập nhật trạng thái thành công", order));
    }
}
