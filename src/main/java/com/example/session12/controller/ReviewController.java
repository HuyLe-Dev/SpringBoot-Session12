package com.example.session12.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.session12.model.dto.ReviewRequest;
import com.example.session12.model.response.ApiResponse;
import com.example.session12.service.ReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    // CUSTOMER đánh giá (Phải có Token)
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/reviews")
    public ResponseEntity<ApiResponse<?>> createReview(@Valid @RequestBody ReviewRequest request) {
        reviewService.createReview(request);
        return ResponseEntity.ok(new ApiResponse<>(201, "Cảm ơn bạn đã đánh giá", null));
    }

    // Ai cũng xem được đánh giá (Public API - Hãy thêm /api/products/*/reviews vào SecurityConfig để permitAll)
    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<ApiResponse<?>> getReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Thành công", reviewService.getReviewsByProduct(productId)));
    }
}