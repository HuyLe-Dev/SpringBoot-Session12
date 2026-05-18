package com.example.session12.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.example.session12.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final OrderRepository orderRepository;

    public BigDecimal getRevenue(String type) {
        LocalDateTime startDate;
        LocalDateTime endDate = LocalDateTime.now();
        LocalDate today = LocalDate.now();

        switch (type.toLowerCase()) {
            case "day":
                startDate = today.atStartOfDay(); // 00:00:00 hôm nay
                break;
            case "month":
                startDate = today.withDayOfMonth(1).atStartOfDay(); // Ngày 1 của tháng này
                break;
            case "year":
                startDate = today.withDayOfYear(1).atStartOfDay(); // Ngày 1 của năm này
                break;
            default:
                throw new IllegalArgumentException("Loại báo cáo không hợp lệ (day/month/year)");
        }

        return orderRepository.calculateRevenue(startDate, endDate);
    }
}