package com.example.session12.controller;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.session12.model.response.ApiResponse;
import com.example.session12.service.ReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    // CHỈ ADMIN xem doanh thu
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<BigDecimal>> getRevenue(@RequestParam(defaultValue = "month") String type) {
        BigDecimal revenue = reportService.getRevenue(type);
        return ResponseEntity.ok(new ApiResponse<>(200, "Doanh thu theo: " + type, revenue));
    }
}
