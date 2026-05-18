package com.example.session12.model.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class OrderRequest {
    @NotEmpty(message = "Giỏ hàng không được để trống")
    private List<OrderItemRequest> items;
}
